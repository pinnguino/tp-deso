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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorFactoresTest {

    @Mock
    private FactorDAO factorDAO;

    @Mock
    private CompetenciaDAO competenciaDAO;

    @Mock
    private PreguntasDAO preguntasDAO;

    @Mock
    private GestorAuditoria gestorAuditoria;

    private GestorFactores gestor;

    void crearGestor() {
        gestor = new GestorFactores(factorDAO, competenciaDAO, preguntasDAO, gestorAuditoria);
    }

    @Test
    void darBajaFactorEliminaSusPreguntasYAuditaCadaUna() {
        crearGestor();
        Factor factor = new Factor();
        factor.setId(1L);
        factor.setNombre("FACTOR");
        factor.setEliminado(false);
        factor.getPreguntas().add(pregunta(10L, "P1"));
        factor.getPreguntas().add(pregunta(11L, "P2"));
        when(factorDAO.buscarPorId(1L)).thenReturn(factor);

        gestor.darBajaFactor(1L, "DOCENTE");

        verify(preguntasDAO).eliminar(10L);
        verify(preguntasDAO).eliminar(11L);
        verify(gestorAuditoria, times(3)).registrarOperacion(any(), any(), any());
        verify(gestorAuditoria).registrarOperacion("DOCENTE", "Baja de pregunta: P1", "Pregunta");
        verify(factorDAO).eliminar(1L);
        verify(gestorAuditoria).registrarOperacion("DOCENTE", "Baja de factor: FACTOR", "Factor");
    }

    @Test
    void darAltaFactorRechazaNroDeOrdenRepetidoEnLaCompetencia() {
        crearGestor();
        Competencia competencia = new Competencia();
        competencia.setId(2L);
        competencia.setNombre("COMPETENCIA");
        Factor existente = new Factor();
        existente.setNroOrden(1);
        existente.setEliminado(false);
        competencia.getFactores().add(existente);
        when(competenciaDAO.buscarPorCriterio("COMPETENCIA")).thenReturn(List.of(competencia));
        when(factorDAO.buscarPorCriterio(null, null)).thenReturn(List.of());

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darAltaFactor(dto(1)));

        assertEquals("El nro de orden ya existe para la competencia seleccionada", excepcion.getMessage());
        verify(factorDAO, never()).guardar(any());
    }

    @Test
    void darAltaFactorInformaTodasLasOmisiones() {
        crearGestor();
        FactorDTO dto = new FactorDTO();

        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> gestor.darAltaFactor(dto));

        assertEquals(5, excepcion.getErrores().size());
    }

    private Pregunta pregunta(Long id, String nombre) {
        Pregunta pregunta = new Pregunta();
        pregunta.setId(id);
        pregunta.setNombre(nombre);
        pregunta.setEliminado(false);
        return pregunta;
    }

    private FactorDTO dto(Integer nroOrden) {
        FactorDTO dto = new FactorDTO();
        dto.setCodigo("F1");
        dto.setNombre("FACTOR NUEVO");
        dto.setDescripcion("DESCRIPCION");
        dto.setNombreCompetencia("COMPETENCIA");
        dto.setNroOrden(nroOrden);
        return dto;
    }
}
