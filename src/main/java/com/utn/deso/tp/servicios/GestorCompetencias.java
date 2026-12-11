package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.dto.CompetenciaDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.TipoCompetencia;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class GestorCompetencias {

    private static final String MENSAJE_DATOS_OBLIGATORIOS = "Los datos de la competencia son obligatorios.";
    private static final String MENSAJE_ID_OBLIGATORIO = "El ID de la competencia es obligatorio.";
    private static final String MENSAJE_COMPETENCIA_NO_EXISTE = "La competencia no existe.";

    private final CompetenciaDAO competenciaDAO;
    private final GestorAuditoria gestorAuditoria;

    public GestorCompetencias(CompetenciaDAO competenciaDAO, GestorAuditoria gestorAuditoria) {
        this.competenciaDAO = competenciaDAO;
        this.gestorAuditoria = gestorAuditoria;
    }

    public List<CompetenciaDTO> gestionarCompetencias(String nombre) {
        return competenciaDAO.buscarPorCriterio(nombre).stream()
                .map(this::convertirADTO)
                .toList();
    }

    public void darAltaCompetencia(CompetenciaDTO dto) {
        validarDatosAlta(dto);
        validarDuplicadosAlta(dto);
        competenciaDAO.guardar(crearCompetencia(dto));
    }

    public void modificarCompetencia(CompetenciaDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException(MENSAJE_DATOS_OBLIGATORIOS);
        }

        Competencia competencia = obtenerCompetencia(dto.getId());
        validarDatosModificacion(dto);

        if (existeNombreDuplicado(dto.getNombre(), dto.getId())) {
            throw new IllegalArgumentException("Ya existe una competencia con el nombre indicado.");
        }

        competencia.setNombre(dto.getNombre());
        competencia.setDescripcion(dto.getDescripcion());

        competenciaDAO.actualizar(competencia);
    }

    @Transactional
    public void darBajaCompetencia(Long id, String usuario) {
        Competencia competencia = obtenerCompetencia(id);

        if (competenciaDAO.estaEnUso(id)) {
            throw new IllegalStateException("La competencia " + competencia.getNombre()
                    + " está siendo usada en la base de datos y no puede eliminarse");
        }

        competenciaDAO.eliminar(id);

        gestorAuditoria.registrarOperacion(usuario, "Eliminar Competencia", "Competencia");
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

    private void validarDatosAlta(CompetenciaDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException(MENSAJE_DATOS_OBLIGATORIOS);
        }
        lanzarSiHayFaltantes(obtenerDatosFaltantes(dto, true));
    }

    private void validarDatosModificacion(CompetenciaDTO dto) {
        lanzarSiHayFaltantes(obtenerDatosFaltantes(dto, false));
    }

    private List<String> obtenerDatosFaltantes(CompetenciaDTO dto, boolean incluirCodigo) {
        List<String> faltantes = new ArrayList<>();
        if (incluirCodigo && (dto.getCodigo() == null || dto.getCodigo().isBlank())) {
            faltantes.add("código");
        }
        if (dto.getNombre() == null || dto.getNombre().isBlank()) {
            faltantes.add("nombre");
        }
        if (dto.getDescripcion() == null || dto.getDescripcion().isBlank()) {
            faltantes.add("descripción");
        }
        return faltantes;
    }

    private void lanzarSiHayFaltantes(List<String> faltantes) {
        if (!faltantes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Faltan datos obligatorios: " + String.join(", ", faltantes) + ".");
        }
    }

    private void validarDuplicadosAlta(CompetenciaDTO dto) {
        List<String> duplicados = new ArrayList<>();
        if (competenciaDAO.buscarPorCodigo(dto.getCodigo()) != null) {
            duplicados.add("código");
        }
        if (existeNombreDuplicado(dto.getNombre(), null)) {
            duplicados.add("nombre");
        }
        if (!duplicados.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ya existe una competencia con el/los siguiente(s) dato(s): "
                            + String.join(", ", duplicados) + ".");
        }
    }

    private boolean existeNombreDuplicado(String nombre, Long idExcluir) {
        return competenciaDAO.buscarPorCriterio(nombre).stream()
                .anyMatch(competencia -> (idExcluir == null || !idExcluir.equals(competencia.getId()))
                        && competencia.getNombre() != null
                        && competencia.getNombre().equalsIgnoreCase(nombre));
    }

    private Competencia crearCompetencia(CompetenciaDTO dto) {
        Competencia competencia = new Competencia();
        competencia.setCodigo(dto.getCodigo());
        competencia.setNombre(dto.getNombre());
        competencia.setDescripcion(dto.getDescripcion());
        if (dto.getTipo() != null && !dto.getTipo().isBlank()) {
            competencia.setTipo(TipoCompetencia.valueOf(dto.getTipo().trim().toUpperCase(Locale.ROOT)));
        }
        competencia.setEliminado(false);
        return competencia;
    }

    private Competencia obtenerCompetencia(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(MENSAJE_ID_OBLIGATORIO);
        }

        Competencia competencia = competenciaDAO.buscarPorId(id);
        if (competencia == null) {
            throw new IllegalArgumentException(MENSAJE_COMPETENCIA_NO_EXISTE);
        }
        return competencia;
    }
}
