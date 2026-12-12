package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.dto.CompetenciaDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.TipoCompetencia;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Gestor de competencias: CU012 (gestionar), CU013 (alta), CU014 (modificar) y CU015 (baja).
 */
@Service
public class GestorCompetencias {

    private static final String MENSAJE_COMPETENCIA_NO_EXISTE = "La competencia no existe";

    private final CompetenciaDAO competenciaDAO;
    private final GestorAuditoria gestorAuditoria;

    public GestorCompetencias(CompetenciaDAO competenciaDAO, GestorAuditoria gestorAuditoria) {
        this.competenciaDAO = competenciaDAO;
        this.gestorAuditoria = gestorAuditoria;
    }

    /**
     * CU012: lista las competencias vigentes cuyo nombre contiene el criterio (todas si es nulo o vacío).
     * El diagrama declara esta operación sin retorno; se devuelve la lista para poder presentarla.
     */
    @Transactional(readOnly = true)
    public List<CompetenciaDTO> gestionarCompetencias(String nombre) {
        return competenciaDAO.buscarPorCriterio(nombre).stream()
                .map(this::convertirADTO)
                .toList();
    }

    /**
     * CU013, pasos 2 y 3.
     */
    @Transactional
    public void darAltaCompetencia(CompetenciaDTO dto) {
        validarDatosObligatorios(dto, true);

        String codigo = normalizar(dto.getCodigo());
        String nombre = normalizar(dto.getNombre());

        // CU013, paso 2.B: el código y/o nombre ya existe
        List<String> duplicados = new ArrayList<>();
        if (competenciaDAO.buscarPorCodigo(codigo) != null) {
            duplicados.add("código");
        }
        if (existeNombreDuplicado(nombre, null)) {
            duplicados.add("nombre");
        }
        if (!duplicados.isEmpty()) {
            throw new ReglaNegocioException("Ya existe una competencia con el/los siguiente(s) dato(s): "
                    + String.join(", ", duplicados));
        }

        Competencia competencia = new Competencia();
        competencia.setCodigo(codigo);
        competencia.setNombre(nombre);
        competencia.setDescripcion(normalizar(dto.getDescripcion()));
        if (dto.getTipo() != null && !dto.getTipo().isBlank()) {
            competencia.setTipo(parsearTipo(dto.getTipo()));
        }
        competencia.setEliminado(false);
        competenciaDAO.guardar(competencia);
    }

    /**
     * CU014, pasos 2 y 3. El código no es editable.
     */
    @Transactional
    public void modificarCompetencia(CompetenciaDTO dto) {
        validarDatosObligatorios(dto, false);
        Competencia competencia = obtenerCompetencia(dto.getId());

        String nombre = normalizar(dto.getNombre());
        // CU014, paso 2.B: el nombre ya existe
        if (existeNombreDuplicado(nombre, competencia.getId())) {
            throw new ReglaNegocioException("Ya existe una competencia con el nombre indicado");
        }

        competencia.setNombre(nombre);
        competencia.setDescripcion(normalizar(dto.getDescripcion()));
        competenciaDAO.actualizar(competencia);
    }

    /**
     * CU015, pasos 2 y 3. Se audita la baja (requerimiento especial de CU015).
     */
    @Transactional
    public void darBajaCompetencia(Long id, String usuario) {
        Competencia competencia = obtenerCompetencia(id);

        if (Boolean.TRUE.equals(competenciaDAO.estaEnUso(id))) {
            throw new ReglaNegocioException("La competencia " + competencia.getNombre()
                    + " está siendo usada en la base de datos y no puede eliminarse");
        }

        competenciaDAO.eliminar(id);
        gestorAuditoria.registrarOperacion(usuario, "Baja de competencia: " + competencia.getNombre(), "Competencia");
    }

    private CompetenciaDTO convertirADTO(Competencia competencia) {
        CompetenciaDTO dto = new CompetenciaDTO();
        dto.setId(competencia.getId());
        dto.setCodigo(competencia.getCodigo());
        dto.setNombre(competencia.getNombre());
        dto.setDescripcion(competencia.getDescripcion());
        dto.setTipo(competencia.getTipo() != null ? competencia.getTipo().name() : null);
        return dto;
    }

    // CU013 y CU014, paso 2.A: se informan TODAS las omisiones
    private void validarDatosObligatorios(CompetenciaDTO dto, boolean incluirCodigo) {
        if (dto == null) {
            throw new ValidacionException(List.of("Los datos de la competencia son obligatorios"));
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
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    private boolean existeNombreDuplicado(String nombre, Long idExcluir) {
        return competenciaDAO.buscarPorCriterio(nombre).stream()
                .anyMatch(competencia -> !Objects.equals(idExcluir, competencia.getId())
                        && nombre.equalsIgnoreCase(competencia.getNombre()));
    }

    private TipoCompetencia parsearTipo(String tipo) {
        try {
            return TipoCompetencia.valueOf(tipo.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ValidacionException(List.of("El tipo de competencia no es válido"));
        }
    }

    private Competencia obtenerCompetencia(Long id) {
        Competencia competencia = id == null ? null : competenciaDAO.buscarPorId(id);
        if (competencia == null || Boolean.TRUE.equals(competencia.getEliminado())) {
            throw new ReglaNegocioException(MENSAJE_COMPETENCIA_NO_EXISTE);
        }
        return competencia;
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    // CU013 y CU014: el ingreso de datos literales es siempre en mayúsculas
    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
