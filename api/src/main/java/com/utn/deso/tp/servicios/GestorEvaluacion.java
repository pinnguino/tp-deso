package com.utn.deso.tp.servicios;

import com.utn.deso.tp.config.ConfiguracionCuestionario;
import com.utn.deso.tp.dao.CandidatosDAO;
import com.utn.deso.tp.dao.CuestionarioDAO;
import com.utn.deso.tp.dao.EvaluacionDAO;
import com.utn.deso.tp.dao.PuestoDAO;
import com.utn.deso.tp.dto.CandidatoAEvaluarDTO;
import com.utn.deso.tp.dto.CandidatoMeritoDTO;
import com.utn.deso.tp.dto.CandidatoClaveDTO;
import com.utn.deso.tp.dto.ComparativoCompetenciaDTO;
import com.utn.deso.tp.dto.EvaluacionResumenDTO;
import com.utn.deso.tp.dto.OrdenMeritoDTO;
import com.utn.deso.tp.dto.PuestoCompetenciaDTO;
import com.utn.deso.tp.dto.ReporteComparativoDTO;
import com.utn.deso.tp.entidad.evaluarcandidatos.Cuestionario;
import com.utn.deso.tp.entidad.evaluarcandidatos.Evaluacion;
import com.utn.deso.tp.entidad.evaluarcandidatos.ResultadoCompetencia;
import com.utn.deso.tp.entidad.evaluarcandidatos.TipoEstado;
import com.utn.deso.tp.entidad.puestos.Puesto;
import com.utn.deso.tp.entidad.puestos.PuestoCompetencia;
import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Gestor de evaluaciones: CU025, CU027 y CU028.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GestorEvaluacion {

    private static final int LONGITUD_CLAVE = 8;
    private static final String ALFABETO_CLAVE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int PREGUNTAS_POR_FACTOR = 2;
    private static final DateTimeFormatter FORMATO_NOMBRE_ARCHIVO = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm");

    private final EvaluacionDAO evaluacionDAO;
    private final CuestionarioDAO cuestionarioDAO;
    private final PuestoDAO puestoDAO;
    private final CandidatosDAO candidatosDAO;
    private final GestorDePuestos gestorPuestos;
    private final ConfiguracionCuestionario configuracion;

    private final SecureRandom random = new SecureRandom();

    @Transactional(readOnly = true)
    public List<CandidatoAEvaluarDTO> validarCuestionariosActivos(List<CandidatoAEvaluarDTO> candidatos) {
        return candidatos.stream()
                .map(candidato -> new CandidatoAEvaluarDTO(
                        candidato.getNroCandidato(),
                        candidato.getApellido(),
                        candidato.getNombre(),
                        candidato.getTipoDocumento(),
                        candidato.getNroDocumento(),
                        cuestionarioDAO.buscarCuestionariosActivos(candidato.getNroCandidato()).isEmpty()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PuestoCompetenciaDTO> seleccionarPuesto(Long idPuesto) {
        return gestorPuestos.getPuestoCompetencia(idPuesto);
    }

    @Transactional(readOnly = true)
    public List<String> validarCondicionesFactores(Long idPuesto) {
        return gestorPuestos.validarCompetenciasFactores(idPuesto);
    }

    @Transactional(readOnly = true)
    public List<CandidatoClaveDTO> generarClaves(List<CandidatoAEvaluarDTO> candidatos) {
        List<CandidatoClaveDTO> resultado = new ArrayList<>();
        Set<String> usadas = new HashSet<>();

        for (CandidatoAEvaluarDTO candidato : candidatos) {
            String clave;
            do {
                clave = generarClaveIngreso();
            } while (usadas.contains(clave) || cuestionarioDAO.existeClaveIngreso(clave));
            usadas.add(clave);
            resultado.add(new CandidatoClaveDTO(candidato.getNroCandidato(), candidato.getApellido(),
                    candidato.getNombre(), candidato.getTipoDocumento(), candidato.getNroDocumento(), clave));
        }
        return resultado;
    }

    @Transactional
    public Evaluacion generarEvaluacion(Long idPuesto, List<CandidatoClaveDTO> claves) {
        Puesto puesto = obtenerPuesto(idPuesto);

        LocalDateTime ahora = LocalDateTime.now();
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setFechaCreacion(ahora);
        evaluacion.setPuesto(puesto);
        evaluacion.setNombreArchivoExcel(ahora.format(FORMATO_NOMBRE_ARCHIVO) + "-"
                + puesto.getNombrePuesto() + ".xls");

        for (CandidatoClaveDTO clave : claves) {
            Candidato candidato = candidatosDAO.buscarPorId(clave.getNroCandidato());
            if (candidato == null) {
                throw new ReglaNegocioException("El candidato " + clave.getNroCandidato() + " no existe");
            }

            Cuestionario cuestionario = new Cuestionario();
            cuestionario.setClaveIngreso(clave.getClaveIngreso());
            cuestionario.setFechaCreacion(ahora);
            cuestionario.setFechaCambioEstado(ahora);
            cuestionario.setEstado(TipoEstado.ACTIVO);
            cuestionario.setCantidadAccesos(0);
            cuestionario.setPuntajeObtenido(0.0);
            cuestionario.setNumPregFactor(PREGUNTAS_POR_FACTOR);
            cuestionario.setNumPregBloque(configuracion.getPreguntasPorBloque());
            cuestionario.setCandidato(candidato);
            evaluacion.agregarCuestionario(cuestionario);
        }

        return evaluacionDAO.guardar(evaluacion);
    }

    @Transactional(readOnly = true)
    public List<EvaluacionResumenDTO> listarEvaluaciones(Long idPuesto) {
        Puesto puesto = obtenerPuesto(idPuesto);
        return evaluacionDAO.buscarPorPuesto(puesto.getId()).stream()
                .map(evaluacion -> new EvaluacionResumenDTO(
                        evaluacion.getId(),
                        evaluacion.getFechaCreacion(),
                        evaluacion.getNombreArchivoExcel(),
                        evaluacion.getCuestionarios().size(),
                        (int) evaluacion.getCuestionarios().stream()
                                .filter(cuestionario -> cuestionario.getEstado() == TipoEstado.COMPLETO)
                                .count()))
                .toList();
    }

    @Transactional(readOnly = true)
    public String nombreArchivoExcel(Long idPuesto) {
        String nombre = evaluacionDAO.buscarPorPuesto(idPuesto).stream()
                .findFirst()
                .map(Evaluacion::getNombreArchivoExcel)
                .orElse(null);
        if (nombre != null) {
            return nombre;
        }
        Puesto puesto = obtenerPuesto(idPuesto);
        return LocalDateTime.now().format(FORMATO_NOMBRE_ARCHIVO) + "-"
                + puesto.getNombrePuesto() + ".xls";
    }

    @Transactional(readOnly = true)
    public ReporteComparativoDTO emitirReporteComparativo(String nroCandidato, Long idPuesto) {
        Puesto puesto = obtenerPuesto(idPuesto);

        Cuestionario cuestionario = cuestionarioDAO.buscarCompletosPorPuesto(idPuesto).stream()
                .filter(candidato -> Objects.equals(candidato.getCandidato().getNroCandidato(), nroCandidato))
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException(
                        "El candidato no posee un cuestionario completo para el puesto"));

        ReporteComparativoDTO dto = new ReporteComparativoDTO();
        dto.setNombrePuesto(puesto.getNombrePuesto());
        dto.setNombreCandidato(cuestionario.getCandidato().getApellido() + ", "
                + cuestionario.getCandidato().getNombre());

        for (PuestoCompetencia puestoCompetencia : puesto.getCompetencias()) {
            ComparativoCompetenciaDTO comparativo = new ComparativoCompetenciaDTO();
            comparativo.setNombreCompetencia(puestoCompetencia.getCompetencia().getNombre());
            comparativo.setPonderacionRequerida(puestoCompetencia.getPonderacionRequerida());
            cuestionario.getResultados().stream()
                    .filter(resultado -> Objects.equals(resultado.getCompetencia().getId(),
                            puestoCompetencia.getCompetencia().getId()))
                    .findFirst()
                    .ifPresent(resultado -> comparativo.setPuntajeObtenido(resultado.getPuntajeObtenido()));
            dto.getCompetencias().add(comparativo);
        }
        return dto;
    }

    @Transactional(readOnly = true)
    public OrdenMeritoDTO emitirOrdenDeMerito(Long idPuesto, List<Long> idsEvaluaciones) {
        Puesto puesto = obtenerPuesto(idPuesto);

        List<Evaluacion> evaluaciones = (idsEvaluaciones == null || idsEvaluaciones.isEmpty())
                ? evaluacionDAO.buscarPorPuesto(idPuesto)
                : idsEvaluaciones.stream()
                        .map(evaluacionDAO::buscarPorId)
                        .filter(Objects::nonNull)
                        .toList();

        if (evaluaciones.isEmpty()) {
            throw new ReglaNegocioException("El puesto no posee evaluaciones");
        }

        OrdenMeritoDTO dto = new OrdenMeritoDTO();
        dto.setNombrePuesto(puesto.getNombrePuesto());
        dto.setEmpresa(puesto.getEmpresa().getRazonSocial());

        List<Cuestionario> cuestionarios = evaluaciones.stream()
                .flatMap(evaluacion -> evaluacion.getCuestionarios().stream())
                .toList();

        for (Cuestionario cuestionario : cuestionarios) {
            CandidatoMeritoDTO candidato = mapearCandidatoMerito(cuestionario);
            if (cuestionario.getEstado() == TipoEstado.COMPLETO) {
                if (cumplePonderaciones(cuestionario, puesto)) {
                    dto.getCandidatosAprobados().add(candidato);
                } else {
                    dto.getCandidatosNoAprobados().add(candidato);
                }
            } else {
                dto.getOtrosCandidatos().add(candidato);
            }
        }

        Comparator<CandidatoMeritoDTO> porPuntaje = Comparator
                .comparing(CandidatoMeritoDTO::getPuntajeObtenido,
                        Comparator.nullsLast(Comparator.reverseOrder()));
        dto.getCandidatosAprobados().sort(porPuntaje);
        dto.getCandidatosNoAprobados().sort(porPuntaje);
        return dto;
    }

    /**
     * CU025 pasos 15 a 17: guarda la lista de candidatos con sus claves en un archivo .xls.
     * La firma agrega el puesto porque el nombre del archivo incluye el nombre de la función.
     */
    @Transactional(readOnly = true)
    public boolean exportarAExcel(String rutaCarpeta, Long idPuesto, List<CandidatoClaveDTO> claves) {
        try {
            Path carpeta = Path.of(rutaCarpeta);
            Files.createDirectories(carpeta);
            Path archivo = carpeta.resolve(nombreArchivoExcel(idPuesto));

            try (HSSFWorkbook libro = construirLibro(claves);
                 OutputStream salida = Files.newOutputStream(archivo)) {
                libro.write(salida);
            }
            return true;
        } catch (IOException e) {
            log.error("No se pudo exportar la lista de candidatos a Excel", e);
            return false;
        }
    }

    /**
     * CU025 pasos 15 a 17 para el navegador: devuelve el contenido del .xls sin escribir en el servidor.
     */
    @Transactional(readOnly = true)
    public byte[] generarExcelClaves(Long idPuesto, List<CandidatoClaveDTO> claves) {
        obtenerPuesto(idPuesto);
        try (HSSFWorkbook libro = construirLibro(claves);
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            log.error("No se pudo generar la lista de candidatos en Excel", e);
            throw new ReglaNegocioException("No se pudo generar el archivo Excel");
        }
    }

    private HSSFWorkbook construirLibro(List<CandidatoClaveDTO> claves) {
        HSSFWorkbook libro = new HSSFWorkbook();
        Sheet hoja = libro.createSheet("Candidatos");
        Row encabezado = hoja.createRow(0);
        String[] titulos = {"Apellido", "Nombre", "Tipo documento", "Nro documento", "Clave de ingreso"};
        for (int i = 0; i < titulos.length; i++) {
            encabezado.createCell(i).setCellValue(titulos[i]);
        }

        int numeroFila = 1;
        for (CandidatoClaveDTO clave : claves) {
            Row fila = hoja.createRow(numeroFila++);
            fila.createCell(0).setCellValue(clave.getApellido());
            fila.createCell(1).setCellValue(clave.getNombre());
            fila.createCell(2).setCellValue(clave.getTipoDocumento());
            fila.createCell(3).setCellValue(clave.getNroDocumento());
            fila.createCell(4).setCellValue(clave.getClaveIngreso());
        }
        return libro;
    }

    private Puesto obtenerPuesto(Long idPuesto) {
        Puesto puesto = idPuesto == null ? null : puestoDAO.buscarPorId(idPuesto);
        if (puesto == null) {
            throw new ReglaNegocioException("El puesto no existe");
        }
        return puesto;
    }

    private boolean cumplePonderaciones(Cuestionario cuestionario, Puesto puesto) {
        for (PuestoCompetencia puestoCompetencia : puesto.getCompetencias()) {
            Double obtenido = cuestionario.getResultados().stream()
                    .filter(resultado -> Objects.equals(resultado.getCompetencia().getId(),
                            puestoCompetencia.getCompetencia().getId()))
                    .map(ResultadoCompetencia::getPuntajeObtenido)
                    .findFirst()
                    .orElse(null);
            if (obtenido == null || puestoCompetencia.getPonderacionRequerida() == null
                    || obtenido < puestoCompetencia.getPonderacionRequerida()) {
                return false;
            }
        }
        return true;
    }

    private CandidatoMeritoDTO mapearCandidatoMerito(Cuestionario cuestionario) {
        Candidato candidato = cuestionario.getCandidato();
        CandidatoMeritoDTO dto = new CandidatoMeritoDTO();
        dto.setTipoDocumento(candidato.getTipoDocumento());
        dto.setNroDocumento(candidato.getNroDocumento());
        dto.setApellido(candidato.getApellido());
        dto.setNombre(candidato.getNombre());
        dto.setPuntajeObtenido(cuestionario.getEstado() == TipoEstado.COMPLETO
                ? cuestionario.getPuntajeObtenido() : null);
        dto.setEstadoCuestionario(cuestionario.getEstado().name());
        dto.setFechaInicio(cuestionario.getFechaInicio());
        dto.setFechaFin(cuestionario.getFechaFin());
        dto.setFechaUltimoIngreso(cuestionario.getFechaUltimoIngreso());
        dto.setCantidadAccesos(cuestionario.getCantidadAccesos());
        return dto;
    }

    private String generarClaveIngreso() {
        StringBuilder clave = new StringBuilder(LONGITUD_CLAVE);
        for (int i = 0; i < LONGITUD_CLAVE; i++) {
            clave.append(ALFABETO_CLAVE.charAt(random.nextInt(ALFABETO_CLAVE.length())));
        }
        return clave.toString();
    }
}
