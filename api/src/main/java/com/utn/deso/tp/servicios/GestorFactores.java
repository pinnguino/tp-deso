package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dao.PreguntasDAO;
import com.utn.deso.tp.dto.FactorDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.Factor;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Gestor de factores: CU016 (gestionar), CU017 (alta), CU018 (modificar) y CU019 (baja).
 */
@Service
@RequiredArgsConstructor
public class GestorFactores {

    private final FactorDAO factorDAO;
    private final CompetenciaDAO competenciaDAO;
    private final PreguntasDAO preguntasDAO;
    private final GestorAuditoria gestorAuditoria;

    /**
     * CU016/CU017, precondición: debe existir al menos una competencia.
     */
    @Transactional(readOnly = true)
    public void gestionarFactores() {
        if (competenciaDAO.buscarPorCriterio(null).isEmpty()) {
            throw new ReglaNegocioException("Para gestionar factores debe existir por lo menos una competencia");
        }
    }

    /**
     * CU016, pasos 2 a 4: lista los factores vigentes que coinciden con los filtros, ordenados por nombre.
     */
    @Transactional(readOnly = true)
    public List<FactorDTO> buscarFactores(String nombreCompetencia, String nombreFactor) {
        return factorDAO.buscarPorCriterio(nombreCompetencia, nombreFactor).stream()
                .filter(factor -> !Boolean.TRUE.equals(factor.getEliminado()))
                .map(this::convertirADTO)
                .sorted(Comparator.comparing(FactorDTO::getNombre,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    /**
     * CU017, pasos 2 y 3.
     */
    @Transactional
    public void darAltaFactor(FactorDTO dto) {
        validarDatosObligatorios(dto, true);

        Competencia competencia = obtenerCompetencia(dto.getNombreCompetencia());
        String codigo = normalizar(dto.getCodigo());
        String nombre = normalizar(dto.getNombre());

        // CU017, paso 2.B: el código y/o nombre ya existe
        boolean repetido = factorDAO.buscarPorCriterio(null, null).stream()
                .anyMatch(f -> codigo.equalsIgnoreCase(f.getCodigo()) || nombre.equalsIgnoreCase(f.getNombre()));
        if (repetido) {
            throw new ReglaNegocioException("El código y/o nombre del factor ya existe");
        }

        // CU017, paso 2.C: el nro de orden ya existe para la competencia seleccionada
        validarNroOrden(competencia, dto.getNroOrden(), null);

        Factor factor = new Factor();
        factor.setCodigo(codigo);
        factor.setNombre(nombre);
        factor.setDescripcion(normalizar(dto.getDescripcion()));
        factor.setNroOrden(dto.getNroOrden());
        factor.setEliminado(false);
        factor.setCompetencia(competencia);

        competencia.getFactores().add(factor);
        factorDAO.guardar(factor);
    }

    /**
     * CU018, pasos 2 y 3. El código no es editable.
     */
    @Transactional
    public void modificarFactor(FactorDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new ReglaNegocioException("El factor no existe");
        }
        Factor factor = obtenerFactor(dto.getId());
        validarDatosObligatorios(dto, false);

        Competencia competencia = obtenerCompetencia(dto.getNombreCompetencia());
        String nombre = normalizar(dto.getNombre());

        // CU018, paso 2.B
        boolean nombreRepetido = factorDAO.buscarPorCriterio(null, null).stream()
                .anyMatch(f -> !Objects.equals(f.getId(), factor.getId()) && nombre.equalsIgnoreCase(f.getNombre()));
        if (nombreRepetido) {
            throw new ReglaNegocioException("El código y/o nombre del factor ya existe");
        }

        // CU018, paso 2.C
        validarNroOrden(competencia, dto.getNroOrden(), factor.getId());

        factor.setNombre(nombre);
        factor.setDescripcion(normalizar(dto.getDescripcion()));
        factor.setNroOrden(dto.getNroOrden());
        if (!Objects.equals(factor.getCompetencia().getId(), competencia.getId())) {
            factor.setCompetencia(competencia);
        }
        factorDAO.actualizar(factor);
    }

    /**
     * CU019, paso 3: baja lógica del factor y de todas sus preguntas. Se registra una auditoría por el factor
     * y una por cada pregunta eliminada (requerimientos especiales de CU019).
     */
    @Transactional
    public void darBajaFactor(Long id, String usuario) {
        Factor factor = obtenerFactor(id);

        List<Pregunta> vigentes = factor.getPreguntas().stream()
                .filter(pregunta -> !Boolean.TRUE.equals(pregunta.getEliminado()))
                .toList();

        for (Pregunta pregunta : vigentes) {
            preguntasDAO.eliminar(pregunta.getId());
            gestorAuditoria.registrarOperacion(usuario, "Baja de pregunta: " + pregunta.getNombre(), "Pregunta");
        }
        factorDAO.eliminar(id);
        gestorAuditoria.registrarOperacion(usuario, "Baja de factor: " + factor.getNombre(), "Factor");
    }

    private Factor obtenerFactor(Long id) {
        Factor factor = id == null ? null : factorDAO.buscarPorId(id);
        if (factor == null || Boolean.TRUE.equals(factor.getEliminado())) {
            throw new ReglaNegocioException("El factor no existe");
        }
        return factor;
    }

    private Competencia obtenerCompetencia(String nombreCompetencia) {
        String nombre = normalizar(nombreCompetencia);
        Competencia competencia = competenciaDAO.buscarPorCriterio(nombre).stream()
                .filter(c -> nombre.equalsIgnoreCase(c.getNombre()))
                .findFirst()
                .orElse(null);
        if (competencia == null) {
            throw new ReglaNegocioException("La competencia seleccionada no existe");
        }
        return competencia;
    }

    private void validarNroOrden(Competencia competencia, Integer nroOrden, Long idFactorExcluido) {
        boolean ocupado = competencia.getFactores().stream()
                .filter(f -> !Boolean.TRUE.equals(f.getEliminado()))
                .filter(f -> idFactorExcluido == null || !idFactorExcluido.equals(f.getId()))
                .anyMatch(f -> Objects.equals(f.getNroOrden(), nroOrden));
        if (ocupado) {
            throw new ReglaNegocioException("El nro de orden ya existe para la competencia seleccionada");
        }
    }

    // CU017 y CU018, paso 2.A: se informan TODAS las omisiones
    private void validarDatosObligatorios(FactorDTO dto, boolean incluirCodigo) {
        if (dto == null) {
            throw new ValidacionException(List.of("Los datos del factor son obligatorios"));
        }
        List<String> errores = new ArrayList<>();
        if (incluirCodigo && esVacio(dto.getCodigo())) {
            errores.add("El campo Código es obligatorio");
        }
        if (esVacio(dto.getNombre())) {
            errores.add("El campo Nombre es obligatorio");
        }
        if (esVacio(dto.getDescripcion())) {
            errores.add("El campo Descripción es obligatorio");
        }
        if (esVacio(dto.getNombreCompetencia())) {
            errores.add("El campo Competencia es obligatorio");
        }
        if (dto.getNroOrden() == null) {
            errores.add("El campo Nro de orden es obligatorio");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    private FactorDTO convertirADTO(Factor factor) {
        FactorDTO dto = new FactorDTO();
        dto.setId(factor.getId());
        dto.setCodigo(factor.getCodigo());
        dto.setNombre(factor.getNombre());
        dto.setDescripcion(factor.getDescripcion());
        dto.setNroOrden(factor.getNroOrden());
        if (factor.getCompetencia() != null) {
            dto.setNombreCompetencia(factor.getCompetencia().getNombre());
        }
        return dto;
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    // CU017 y CU018: el ingreso de datos literales es siempre en mayúsculas
    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
