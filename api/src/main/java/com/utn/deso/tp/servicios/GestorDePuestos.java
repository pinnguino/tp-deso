package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.dao.PuestoDAO;
import com.utn.deso.tp.dto.PuestoCompetenciaDTO;
import com.utn.deso.tp.dto.PuestoDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.Factor;
import com.utn.deso.tp.entidad.puestos.Empresa;
import com.utn.deso.tp.entidad.puestos.Puesto;
import com.utn.deso.tp.entidad.puestos.PuestoCompetencia;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Gestor de puestos o funciones: CU008, CU009, CU010 y CU011.
 */
@Service
@RequiredArgsConstructor
public class GestorDePuestos {

    private static final double PONDERACION_MINIMA = 0.0;
    private static final double PONDERACION_MAXIMA = 10.0;
    private static final int PREGUNTAS_MINIMAS_POR_FACTOR = 2;

    private final PuestoDAO puestoDAO;
    private final CompetenciaDAO competenciaDAO;
    private final GestorAuditoria gestorAuditoria;

    @Transactional
    public void darAltaPuesto(PuestoDTO dto) {
        String codigo = normalizar(dto.getCodigo());
        String nombre = normalizar(dto.getNombrePuesto());
        String descripcion = normalizar(dto.getDescripcion());
        String empresa = normalizar(dto.getEmpresa());

        List<String> errores = new ArrayList<>();
        validarDatos(codigo, nombre, descripcion, empresa, dto.getCompetencias(), errores);
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        if (puestoDAO.existePorCodigo(codigo) || puestoDAO.buscarPorNombre(nombre).isPresent()) {
            throw new ReglaNegocioException("El código y/o nombre del puesto ya existen");
        }

        Empresa empresaEntidad = puestoDAO.buscarEmpresaPorRazonSocial(empresa)
                .orElseThrow(() -> new ReglaNegocioException("La empresa indicada no existe"));

        Puesto puesto = new Puesto();
        puesto.setCodigo(codigo);
        puesto.setNombrePuesto(nombre);
        puesto.setDescripcion(descripcion);
        puesto.setEmpresa(empresaEntidad);
        puesto.setEliminado(false);
        cargarCompetencias(puesto, dto.getCompetencias());

        puestoDAO.guardar(puesto);
    }

    @Transactional
    public void modificarPuesto(PuestoDTO dto) {
        if (dto.getId() == null) {
            throw new ReglaNegocioException("El puesto no existe");
        }
        Puesto puesto = obtenerPuesto(dto.getId());

        String nombre = normalizar(dto.getNombrePuesto());
        String descripcion = normalizar(dto.getDescripcion());
        String empresa = normalizar(dto.getEmpresa());

        List<String> errores = new ArrayList<>();
        validarDatos(puesto.getCodigo(), nombre, descripcion, empresa, dto.getCompetencias(), errores);
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        boolean nombreRepetido = puestoDAO.buscarPorNombre(nombre)
                .filter(otro -> !Objects.equals(otro.getId(), puesto.getId()))
                .isPresent();
        if (nombreRepetido) {
            throw new ReglaNegocioException("El nombre del puesto ya existe");
        }

        Set<Long> competenciasActuales = puesto.getCompetencias().stream()
                .map(puestoCompetencia -> puestoCompetencia.getCompetencia().getId())
                .collect(Collectors.toSet());
        Set<Long> competenciasNuevas = dto.getCompetencias().stream()
                .map(PuestoCompetenciaDTO::getIdCompetencia)
                .collect(Collectors.toSet());

        if (!competenciasActuales.equals(competenciasNuevas) && puestoDAO.existeCuestionarioParaPuesto(puesto.getId())) {
            throw new ReglaNegocioException("El puesto " + puesto.getNombrePuesto()
                    + " posee cuestionarios generados: no se pueden agregar ni quitar competencias");
        }

        Empresa empresaEntidad = puestoDAO.buscarEmpresaPorRazonSocial(empresa)
                .orElseThrow(() -> new ReglaNegocioException("La empresa indicada no existe"));

        puesto.setNombrePuesto(nombre);
        puesto.setDescripcion(descripcion);
        puesto.setEmpresa(empresaEntidad);
        puesto.getCompetencias().clear();
        cargarCompetencias(puesto, dto.getCompetencias());

        puestoDAO.actualizar(puesto);
    }

    /**
     * CU011. El nombre de usuario se recibe por parámetro porque el requerimiento especial
     * exige registrar quién eliminó el puesto y la firma del diagrama no lo prevé.
     */
    @Transactional
    public void darBajaPuesto(Long idPuesto, String usuario) {
        Puesto puesto = obtenerPuesto(idPuesto);

        if (puestoDAO.existeEvaluacionParaPuesto(idPuesto)) {
            throw new ReglaNegocioException("El puesto " + puesto.getNombrePuesto()
                    + " está siendo usado en la base de datos y no puede eliminarse");
        }

        puestoDAO.eliminar(idPuesto);
        gestorAuditoria.registrarOperacion(usuario, "Baja de puesto: " + puesto.getNombrePuesto(), "Puesto");
    }

    @Transactional(readOnly = true)
    public PuestoDTO buscarPuestoPorId(Long id) {
        return mapearCompleto(obtenerPuesto(id));
    }

    @Transactional(readOnly = true)
    public List<PuestoDTO> filtrarBusquedaPuestos(String codigo, String nombre, String empresa) {
        return puestoDAO.buscarPorCriterio(normalizar(codigo), normalizar(nombre), normalizar(empresa))
                .stream()
                .map(this::mapearResumen)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PuestoCompetenciaDTO> getPuestoCompetencia(Long idPuesto) {
        Puesto puesto = obtenerPuesto(idPuesto);

        return puesto.getCompetencias().stream()
                .map(puestoCompetencia -> new PuestoCompetenciaDTO(
                        puestoCompetencia.getCompetencia().getId(),
                        puestoCompetencia.getCompetencia().getNombre(),
                        puestoCompetencia.getPonderacionRequerida()))
                .toList();
    }

    /**
     * CU025 paso 9.A: devuelve las competencias que no tienen al menos un factor con dos preguntas.
     */
    @Transactional(readOnly = true)
    public List<String> validarCompetenciasFactores(Long idPuesto) {
        Puesto puesto = obtenerPuesto(idPuesto);

        List<String> noEvaluables = new ArrayList<>();
        for (PuestoCompetencia puestoCompetencia : puesto.getCompetencias()) {
            Competencia competencia = puestoCompetencia.getCompetencia();
            boolean evaluable = competencia.getFactores().stream()
                    .filter(factor -> !Boolean.TRUE.equals(factor.getEliminado()))
                    .anyMatch(factor -> contarPreguntasVigentes(factor) >= PREGUNTAS_MINIMAS_POR_FACTOR);
            if (!evaluable) {
                noEvaluables.add(competencia.getNombre());
            }
        }
        return noEvaluables;
    }

    private Puesto obtenerPuesto(Long idPuesto) {
        Puesto puesto = idPuesto == null ? null : puestoDAO.buscarPorId(idPuesto);
        if (puesto == null) {
            throw new ReglaNegocioException("El puesto no existe");
        }
        return puesto;
    }

    private long contarPreguntasVigentes(Factor factor) {
        return factor.getPreguntas().stream()
                .filter(pregunta -> !Boolean.TRUE.equals(pregunta.getEliminado()))
                .count();
    }

    private void cargarCompetencias(Puesto puesto, List<PuestoCompetenciaDTO> competencias) {
        for (PuestoCompetenciaDTO dto : competencias) {
            Competencia competencia = competenciaDAO.buscarPorId(dto.getIdCompetencia());
            if (competencia == null || Boolean.TRUE.equals(competencia.getEliminado())) {
                throw new ReglaNegocioException("La competencia " + dto.getIdCompetencia() + " no existe");
            }
            PuestoCompetencia puestoCompetencia = new PuestoCompetencia();
            puestoCompetencia.setCompetencia(competencia);
            puestoCompetencia.setPonderacionRequerida(dto.getPonderacionRequerida());
            puesto.agregarCompetencia(puestoCompetencia);
        }
    }

    private void validarDatos(String codigo, String nombre, String descripcion, String empresa,
                              List<PuestoCompetenciaDTO> competencias, List<String> errores) {
        if (codigo.isEmpty()) {
            errores.add("El campo Código es obligatorio");
        }
        if (nombre.isEmpty()) {
            errores.add("El campo Nombre del Puesto es obligatorio");
        }
        if (descripcion.isEmpty()) {
            errores.add("El campo Descripción es obligatorio");
        }
        if (empresa.isEmpty()) {
            errores.add("El campo Empresa es obligatorio");
        }
        if (competencias == null || competencias.isEmpty()) {
            errores.add("Debe cargar al menos una competencia con su ponderación");
            return;
        }

        Set<Long> ids = new HashSet<>();
        for (PuestoCompetenciaDTO competencia : competencias) {
            if (competencia.getIdCompetencia() == null) {
                errores.add("Cada competencia debe estar identificada");
                continue;
            }
            if (!ids.add(competencia.getIdCompetencia())) {
                errores.add("La competencia " + competencia.getIdCompetencia() + " está repetida");
            }
            if (competencia.getPonderacionRequerida() == null) {
                errores.add("La competencia " + competencia.getIdCompetencia() + " no tiene ponderación");
            } else if (competencia.getPonderacionRequerida() < PONDERACION_MINIMA
                    || competencia.getPonderacionRequerida() > PONDERACION_MAXIMA) {
                errores.add("La ponderación de la competencia " + competencia.getIdCompetencia()
                        + " debe estar entre 0 y 10");
            }
        }
    }

    private PuestoDTO mapearCompleto(Puesto puesto) {
        PuestoDTO dto = new PuestoDTO();
        dto.setId(puesto.getId());
        dto.setCodigo(puesto.getCodigo());
        dto.setNombrePuesto(puesto.getNombrePuesto());
        dto.setDescripcion(puesto.getDescripcion());
        dto.setEmpresa(puesto.getEmpresa().getRazonSocial());
        dto.setCompetencias(new ArrayList<>(puesto.getCompetencias().stream()
                .map(puestoCompetencia -> new PuestoCompetenciaDTO(
                        puestoCompetencia.getCompetencia().getId(),
                        puestoCompetencia.getCompetencia().getNombre(),
                        puestoCompetencia.getPonderacionRequerida()))
                .toList()));
        return dto;
    }

    private PuestoDTO mapearResumen(Puesto puesto) {
        PuestoDTO dto = new PuestoDTO();
        dto.setId(puesto.getId());
        dto.setCodigo(puesto.getCodigo());
        dto.setNombrePuesto(puesto.getNombrePuesto());
        dto.setDescripcion(puesto.getDescripcion());
        dto.setEmpresa(puesto.getEmpresa().getRazonSocial());
        return dto;
    }

    // CU009 y CU010: el ingreso de datos literales es siempre en mayúsculas
    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
