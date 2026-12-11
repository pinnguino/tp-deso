package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.dto.CompetenciaDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.TipoCompetencia;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorCompetenciasTest {

    @Mock
    private CompetenciaDAO competenciaDAO;

    @Mock
    private GestorAuditoria gestorAuditoria;

    private GestorCompetencias gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorCompetencias(competenciaDAO, gestorAuditoria);
    }

    @Test
    void darAltaCompetenciaRechazaCodigoYNombreDuplicados() {
        Competencia existente = competencia(7L, "NOMBRE");
        when(competenciaDAO.buscarPorCodigo("C1")).thenReturn(existente);
        when(competenciaDAO.buscarPorCriterio("NOMBRE")).thenReturn(List.of(existente));

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darAltaCompetencia(dto("C1", "NOMBRE")));

        assertEquals("Ya existe una competencia con el/los siguiente(s) dato(s): código, nombre",
                excepcion.getMessage());
        verify(competenciaDAO, never()).guardar(any());
    }

    @Test
    void darAltaCompetenciaGuardaEnMayusculas() {
        when(competenciaDAO.buscarPorCodigo("C2")).thenReturn(null);
        when(competenciaDAO.buscarPorCriterio("NUEVA")).thenReturn(List.of());

        gestor.darAltaCompetencia(dto("c2", "nueva"));

        verify(competenciaDAO).guardar(any(Competencia.class));
    }

    @Test
    void darAltaCompetenciaInformaOmisiones() {
        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> gestor.darAltaCompetencia(new CompetenciaDTO()));

        assertEquals(3, excepcion.getErrores().size());
    }

    @Test
    void darBajaCompetenciaRechazaCompetenciaEnUso() {
        when(competenciaDAO.buscarPorId(7L)).thenReturn(competencia(7L, "NOMBRE"));
        when(competenciaDAO.estaEnUso(7L)).thenReturn(true);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darBajaCompetencia(7L, "DOCENTE"));

        assertEquals("La competencia NOMBRE está siendo usada en la base de datos y no puede eliminarse",
                excepcion.getMessage());
        verify(competenciaDAO, never()).eliminar(any());
    }

    @Test
    void darBajaCompetenciaEliminaYAudita() {
        when(competenciaDAO.buscarPorId(7L)).thenReturn(competencia(7L, "NOMBRE"));
        when(competenciaDAO.estaEnUso(7L)).thenReturn(false);

        gestor.darBajaCompetencia(7L, "DOCENTE");

        verify(competenciaDAO).eliminar(7L);
        verify(gestorAuditoria).registrarOperacion("DOCENTE", "Baja de competencia: NOMBRE", "Competencia");
    }

    @Test
    void gestionarCompetenciasDevuelveLasQueCoincidenConElNombre() {
        Competencia competencia = competencia(7L, "NOMBRE");
        competencia.setCodigo("C1");
        competencia.setDescripcion("DESCRIPCION");
        competencia.setTipo(TipoCompetencia.TECNICA);
        when(competenciaDAO.buscarPorCriterio("NOM")).thenReturn(List.of(competencia));

        List<CompetenciaDTO> resultado = gestor.gestionarCompetencias("NOM");

        assertEquals(1, resultado.size());
        assertEquals(7L, resultado.get(0).getId());
        assertEquals("C1", resultado.get(0).getCodigo());
        assertEquals("NOMBRE", resultado.get(0).getNombre());
        assertEquals("TECNICA", resultado.get(0).getTipo());
    }

    @Test
    void modificarCompetenciaActualizaNombreYDescripcion() {
        Competencia competencia = competencia(7L, "NOMBRE");
        when(competenciaDAO.buscarPorId(7L)).thenReturn(competencia);
        when(competenciaDAO.buscarPorCriterio("NUEVO NOMBRE")).thenReturn(List.of(competencia));
        CompetenciaDTO dto = dto(null, "nuevo nombre");
        dto.setId(7L);
        dto.setDescripcion("nueva descripcion");

        gestor.modificarCompetencia(dto);

        verify(competenciaDAO).actualizar(competencia);
        assertEquals("NUEVO NOMBRE", competencia.getNombre());
        assertEquals("NUEVA DESCRIPCION", competencia.getDescripcion());
    }

    private Competencia competencia(Long id, String nombre) {
        Competencia competencia = new Competencia();
        competencia.setId(id);
        competencia.setNombre(nombre);
        competencia.setEliminado(false);
        return competencia;
    }

    private CompetenciaDTO dto(String codigo, String nombre) {
        CompetenciaDTO dto = new CompetenciaDTO();
        dto.setCodigo(codigo);
        dto.setNombre(nombre);
        dto.setDescripcion("DESCRIPCION");
        return dto;
    }
}
