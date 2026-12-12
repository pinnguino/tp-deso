package com.utn.deso.tp.servicios;

import com.utn.deso.tp.config.ConfiguracionCuestionario;
import com.utn.deso.tp.dao.CuestionarioDAO;
import com.utn.deso.tp.dto.CuestionarioDTO;
import com.utn.deso.tp.dto.ItemRespuestaDTO;
import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.Factor;
import com.utn.deso.tp.entidad.evaluarcandidatos.Cuestionario;
import com.utn.deso.tp.entidad.evaluarcandidatos.RespuestaCuestionario;
import com.utn.deso.tp.entidad.evaluarcandidatos.ResultadoCompetencia;
import com.utn.deso.tp.entidad.evaluarcandidatos.TipoEstado;
import com.utn.deso.tp.entidad.preguntas.ItemsRespuesta;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import com.utn.deso.tp.entidad.puestos.PuestoCompetencia;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Gestor de cuestionarios: CU026 (completar cuestionario) y CU032 (finalizar cuestionarios vencidos).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GestorCuestionarios {

    private static final int PREGUNTAS_POR_FACTOR = 2;

    private final CuestionarioDAO cuestionarioDAO;
    private final ConfiguracionCuestionario configuracion;

    @Transactional(readOnly = true)
    public CuestionarioDTO obtenerCuestionarioActivo(String nroCandidato) {
        Cuestionario cuestionario = cuestionarioDAO.buscarActivoPorCandidato(nroCandidato);
        if (cuestionario == null) {
            throw new ReglaNegocioException("El candidato no posee un cuestionario activo o en proceso");
        }

        if (cuestionario.getEstado() == TipoEstado.ACTIVO) {
            return mapearCabecera(cuestionario, 0, 0, List.of());
        }
        return mapearBloqueActual(cuestionario);
    }

    @Transactional
    public CuestionarioDTO iniciarCuestionario(Long idCuestionario) {
        Cuestionario cuestionario = buscarCuestionario(idCuestionario);
        LocalDateTime ahora = LocalDateTime.now();

        if (cuestionario.getEstado() != TipoEstado.ACTIVO
                && cuestionario.getEstado() != TipoEstado.EN_PROCESO) {
            throw new ReglaNegocioException("El cuestionario no se encuentra activo");
        }

        int accesos = cuestionario.getCantidadAccesos() == null ? 0 : cuestionario.getCantidadAccesos();
        if (accesos >= configuracion.getCantidadMaximaAccesos()) {
            cambiarEstado(cuestionario, TipoEstado.INCOMPLETO, ahora);
            cuestionarioDAO.actualizar(cuestionario);
            throw new ReglaNegocioException("Se ha superado la cantidad máxima de accesos permitidos");
        }

        if (cuestionario.getFechaInicio() != null
                && cuestionario.getFechaInicio()
                        .plusMinutes(configuracion.getTiempoMaximoCompletarMinutos())
                        .isBefore(ahora)) {
            cambiarEstado(cuestionario, TipoEstado.INCOMPLETO, ahora);
            cuestionarioDAO.actualizar(cuestionario);
            throw new ReglaNegocioException("Se ha superado el tiempo máximo para completar el cuestionario");
        }

        if (cuestionario.getEstado() == TipoEstado.ACTIVO
                && cuestionario.getFechaCreacion()
                        .plusMinutes(configuracion.getTiempoMaximoActivoMinutos())
                        .isBefore(ahora)) {
            cambiarEstado(cuestionario, TipoEstado.SIN_CONTESTAR, ahora);
            cuestionarioDAO.actualizar(cuestionario);
            throw new ReglaNegocioException("Se ha superado el tiempo máximo permitido para el estado activo");
        }

        if (cuestionario.getEstado() == TipoEstado.ACTIVO) {
            asignarPreguntas(cuestionario);
            cuestionario.setFechaInicio(ahora);
            cuestionario.setNumPregFactor(PREGUNTAS_POR_FACTOR);
            cuestionario.setNumPregBloque(configuracion.getPreguntasPorBloque());
            cambiarEstado(cuestionario, TipoEstado.EN_PROCESO, ahora);
        }

        cuestionario.setCantidadAccesos(accesos + 1);
        cuestionario.setFechaUltimoIngreso(ahora);
        cuestionarioDAO.actualizar(cuestionario);

        return mapearBloqueActual(cuestionario);
    }

    @Transactional
    public CuestionarioDTO guardarRespuestasBloque(Long idCuestionario, Map<Long, Long> respuestas) {
        Cuestionario cuestionario = buscarCuestionario(idCuestionario);

        if (cuestionario.getEstado() != TipoEstado.EN_PROCESO) {
            throw new ReglaNegocioException("El cuestionario no se encuentra en proceso");
        }

        Map<Long, Long> seleccion = respuestas == null ? Map.of() : respuestas;

        List<RespuestaCuestionario> pendientes = cuestionario.getRespuestas().stream()
                .filter(respuesta -> respuesta.getItemsRespuesta() == null)
                .toList();
        int bloque = pendientes.stream()
                .mapToInt(RespuestaCuestionario::getNumeroBloque)
                .min()
                .orElse(0);
        List<RespuestaCuestionario> delBloque = pendientes.stream()
                .filter(respuesta -> Objects.equals(respuesta.getNumeroBloque(), bloque))
                .toList();

        List<String> errores = new ArrayList<>();
        for (RespuestaCuestionario respuesta : delBloque) {
            Long idItem = seleccion.get(respuesta.getPregunta().getId());
            if (idItem == null) {
                errores.add("Pregunta sin responder: " + respuesta.getPregunta().getNombre());
                continue;
            }
            ItemsRespuesta item = respuesta.getPregunta().getItems().stream()
                    .filter(candidato -> Objects.equals(candidato.getId(), idItem))
                    .findFirst()
                    .orElse(null);
            if (item == null) {
                errores.add("La opción seleccionada no pertenece a la pregunta " + respuesta.getPregunta().getNombre());
            } else {
                respuesta.setItemsRespuesta(item);
                respuesta.setFechaRespuesta(LocalDateTime.now());
            }
        }

        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        if (cuestionario.getRespuestas().stream().allMatch(respuesta -> respuesta.getItemsRespuesta() != null)) {
            calcularResultados(cuestionario);
            LocalDateTime fin = LocalDateTime.now();
            cuestionario.setEstado(TipoEstado.COMPLETO);
            cuestionario.setFechaFin(fin);
            cuestionario.setFechaCambioEstado(fin);
        }

        cuestionarioDAO.actualizar(cuestionario);
        return mapearBloqueActual(cuestionario);
    }

    @Transactional
    public void finalizarCuestionariosVencidos() {
        LocalDateTime ahora = LocalDateTime.now();
        log.info("Inicio de finalización de cuestionarios vencidos: {}", ahora);

        LocalDateTime limiteProceso = ahora.minusMinutes(configuracion.getTiempoMaximoCompletarMinutos());
        List<Cuestionario> enProceso = cuestionarioDAO.buscarEnProcesoVencidos(limiteProceso);
        enProceso.forEach(cuestionario -> cambiarEstado(cuestionario, TipoEstado.INCOMPLETO, ahora));
        cuestionarioDAO.saveAll(enProceso);

        LocalDateTime limiteActivo = ahora.minusMinutes(configuracion.getTiempoMaximoActivoMinutos());
        List<Cuestionario> activos = cuestionarioDAO.buscarActivosVencidos(limiteActivo);
        activos.forEach(cuestionario -> cambiarEstado(cuestionario, TipoEstado.SIN_CONTESTAR, ahora));
        cuestionarioDAO.saveAll(activos);

        log.info("Fin de finalización de cuestionarios vencidos: {} (incompletos: {}, sin contestar: {})",
                LocalDateTime.now(), enProceso.size(), activos.size());
    }

    private Cuestionario buscarCuestionario(Long idCuestionario) {
        Cuestionario cuestionario = idCuestionario == null ? null : cuestionarioDAO.buscarPorId(idCuestionario);
        if (cuestionario == null) {
            throw new ReglaNegocioException("El cuestionario no existe");
        }
        return cuestionario;
    }

    private void cambiarEstado(Cuestionario cuestionario, TipoEstado estado, LocalDateTime momento) {
        cuestionario.setEstado(estado);
        cuestionario.setFechaCambioEstado(momento);
    }

    /**
     * CU026 paso 3: dos preguntas al azar por cada factor con al menos dos preguntas,
     * mezcladas y agrupadas en bloques de "preguntas por bloque".
     */
    private void asignarPreguntas(Cuestionario cuestionario) {
        if (!cuestionario.getRespuestas().isEmpty()) {
            return;
        }

        List<String> noEvaluables = new ArrayList<>();
        List<Pregunta> seleccionadas = new ArrayList<>();

        for (PuestoCompetencia puestoCompetencia : cuestionario.getEvaluacion().getPuesto().getCompetencias()) {
            Competencia competencia = puestoCompetencia.getCompetencia();
            boolean competenciaEvaluable = false;

            for (Factor factor : competencia.getFactores()) {
                if (Boolean.TRUE.equals(factor.getEliminado())) {
                    continue;
                }
                List<Pregunta> vigentes = factor.getPreguntas().stream()
                        .filter(pregunta -> !Boolean.TRUE.equals(pregunta.getEliminado()))
                        .toList();
                if (vigentes.size() < PREGUNTAS_POR_FACTOR) {
                    continue;
                }
                competenciaEvaluable = true;
                List<Pregunta> mezcladas = new ArrayList<>(vigentes);
                Collections.shuffle(mezcladas);
                seleccionadas.addAll(mezcladas.subList(0, PREGUNTAS_POR_FACTOR));
            }

            if (!competenciaEvaluable) {
                noEvaluables.add(competencia.getNombre());
            }
        }

        if (!noEvaluables.isEmpty()) {
            throw new ReglaNegocioException(
                    "Las siguientes competencias no pueden ser evaluadas: " + String.join(", ", noEvaluables));
        }

        Collections.shuffle(seleccionadas);
        int porBloque = Math.max(1, configuracion.getPreguntasPorBloque());
        for (int i = 0; i < seleccionadas.size(); i++) {
            RespuestaCuestionario respuesta = new RespuestaCuestionario();
            respuesta.setPregunta(seleccionadas.get(i));
            respuesta.setNumeroBloque((i / porBloque) + 1);
            cuestionario.agregarRespuesta(respuesta);
        }
    }

    /**
     * CU026, observación (3): total del factor = suma de ponderaciones / 2;
     * total de la competencia = promedio de los factores evaluados.
     * [ACLARAR] La observación pide guardar el total del factor "en el factor", pero Factor no tiene
     * ese campo y es un dato propio de cada cuestionario; se calcula en memoria.
     */
    private void calcularResultados(Cuestionario cuestionario) {
        LocalDateTime ahora = LocalDateTime.now();
        double puntajeTotal = 0.0;

        for (PuestoCompetencia puestoCompetencia : cuestionario.getEvaluacion().getPuesto().getCompetencias()) {
            Competencia competencia = puestoCompetencia.getCompetencia();
            double sumaCompetencia = 0.0;
            int factoresEvaluados = 0;

            for (Factor factor : competencia.getFactores()) {
                List<RespuestaCuestionario> delFactor = cuestionario.getRespuestas().stream()
                        .filter(respuesta -> respuesta.getItemsRespuesta() != null
                                && respuesta.getPregunta().getFactor() != null
                                && Objects.equals(respuesta.getPregunta().getFactor().getId(), factor.getId()))
                        .toList();
                if (delFactor.isEmpty()) {
                    continue;
                }
                double suma = delFactor.stream()
                        .mapToDouble(respuesta -> respuesta.getItemsRespuesta().getPonderacion())
                        .sum();
                sumaCompetencia += suma / PREGUNTAS_POR_FACTOR;
                factoresEvaluados++;
            }

            if (factoresEvaluados == 0) {
                continue;
            }

            ResultadoCompetencia resultado = new ResultadoCompetencia();
            resultado.setCompetencia(competencia);
            resultado.setPuntajeObtenido(sumaCompetencia / factoresEvaluados);
            resultado.setFechaCalculo(ahora);
            cuestionario.agregarResultado(resultado);
            puntajeTotal += resultado.getPuntajeObtenido();
        }

        cuestionario.setPuntajeObtenido(puntajeTotal);
    }

    private CuestionarioDTO mapearBloqueActual(Cuestionario cuestionario) {
        List<RespuestaCuestionario> respuestas = cuestionario.getRespuestas();
        int totalBloques = respuestas.stream()
                .mapToInt(RespuestaCuestionario::getNumeroBloque)
                .max()
                .orElse(0);
        int bloqueActual = respuestas.stream()
                .filter(respuesta -> respuesta.getItemsRespuesta() == null)
                .mapToInt(RespuestaCuestionario::getNumeroBloque)
                .min()
                .orElse(totalBloques);

        List<PreguntaDTO> preguntas = respuestas.stream()
                .filter(respuesta -> Objects.equals(respuesta.getNumeroBloque(), bloqueActual))
                .map(this::mapearPregunta)
                .toList();

        return mapearCabecera(cuestionario, bloqueActual, totalBloques, preguntas);
    }

    private CuestionarioDTO mapearCabecera(Cuestionario cuestionario, int bloqueActual, int totalBloques,
                                           List<PreguntaDTO> preguntas) {
        CuestionarioDTO dto = new CuestionarioDTO();
        dto.setIdCuestionario(cuestionario.getId());
        dto.setNombrePuesto(cuestionario.getEvaluacion().getPuesto().getNombrePuesto());
        dto.setEstado(cuestionario.getEstado().name());
        dto.setCantidadPreguntas(cuestionario.getRespuestas().size());
        dto.setBloqueActual(bloqueActual);
        dto.setTotalBloques(totalBloques);
        dto.setPreguntas(new ArrayList<>(preguntas));
        return dto;
    }

    private PreguntaDTO mapearPregunta(RespuestaCuestionario respuesta) {
        Pregunta pregunta = respuesta.getPregunta();
        PreguntaDTO dto = new PreguntaDTO();
        dto.setId(pregunta.getId());
        dto.setNombre(pregunta.getNombre());
        dto.setEnunciado(pregunta.getEnunciado());
        dto.setDescripcion(pregunta.getDescripcion());

        Factor factor = pregunta.getFactor();
        if (factor != null) {
            dto.setIdFactor(factor.getId());
            dto.setNombreFactor(factor.getNombre());
            if (factor.getCompetencia() != null) {
                dto.setNombreCompetencia(factor.getCompetencia().getNombre());
            }
        }

        List<ItemRespuestaDTO> items = pregunta.getItems().stream()
                .map(item -> new ItemRespuestaDTO(item.getId(), item.getOrden(),
                        item.getDescripcion(), item.getPonderacion()))
                .toList();
        dto.setRespuestas(new ArrayList<>(items));

        if (!pregunta.getItems().isEmpty() && pregunta.getItems().get(0).getOpcionDeRespuesta() != null) {
            dto.setIdOpcionRespuesta(pregunta.getItems().get(0).getOpcionDeRespuesta().getId());
        }
        return dto;
    }
}
