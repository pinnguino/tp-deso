package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dao.OpcionDeRespuestaDAO;
import com.utn.deso.tp.dao.PreguntasDAO;
import com.utn.deso.tp.dto.ItemRespuestaDTO;
import com.utn.deso.tp.dto.OpcionDeRespuestaDTO;
import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.entidad.competencias.Factor;
import com.utn.deso.tp.entidad.preguntas.ItemOpcionDeRespuesta;
import com.utn.deso.tp.entidad.preguntas.OpcionDeRespuesta;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorPreguntasTest {

    @Mock
    private PreguntasDAO preguntasDAO;

    @Mock
    private OpcionDeRespuestaDAO opcionDeRespuestaDAO;

    @Mock
    private FactorDAO factorDAO;

    @Mock
    private GestorAuditoria gestorAuditoria;

    private GestorPreguntas gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorPreguntas(preguntasDAO, opcionDeRespuestaDAO, factorDAO, gestorAuditoria);
    }

    @Test
    void darAltaPreguntaGuardaItemsConOrdenYDescripcionDeLaOpcion() {
        Factor factor = factor(1L);
        OpcionDeRespuesta opcion = opcionConItems(5L);
        when(factorDAO.buscarPorId(1L)).thenReturn(factor);
        when(opcionDeRespuestaDAO.buscarPorId(5L)).thenReturn(opcion);
        when(preguntasDAO.existePregunta("NOMBRE", "ENUNCIADO", 1L)).thenReturn(false);

        gestor.darAltaPregunta(dtoPregunta(List.of(ponderado(1, 4.0), ponderado(2, 6.0))));

        ArgumentCaptor<Pregunta> captor = ArgumentCaptor.forClass(Pregunta.class);
        verify(preguntasDAO).guardar(captor.capture());
        Pregunta pregunta = captor.getValue();
        assertEquals(2, pregunta.getItems().size());
        assertEquals("A", pregunta.getItems().get(0).getDescripcion());
        assertEquals(4.0, pregunta.getItems().get(0).getPonderacion());
        assertEquals(factor, pregunta.getFactor());
    }

    @Test
    void darAltaPreguntaRechazaPonderacionesQueNoSuman10() {
        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> gestor.darAltaPregunta(dtoPregunta(List.of(ponderado(1, 4.0), ponderado(2, 5.0)))));

        assertEquals("Las ponderaciones de las respuestas deben sumar exactamente 10 puntos",
                excepcion.getErrores().get(0));
        verify(preguntasDAO, never()).guardar(any());
    }

    @Test
    void darAltaPreguntaRechazaPreguntaExistenteEnElMismoFactor() {
        when(factorDAO.buscarPorId(1L)).thenReturn(factor(1L));
        when(opcionDeRespuestaDAO.buscarPorId(5L)).thenReturn(opcionConItems(5L));
        when(preguntasDAO.existePregunta("NOMBRE", "ENUNCIADO", 1L)).thenReturn(true);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darAltaPregunta(dtoPregunta(List.of(ponderado(1, 4.0), ponderado(2, 6.0)))));

        assertEquals("La pregunta ya existe definida para esa competencia y factor", excepcion.getMessage());
    }

    @Test
    void darBajaPreguntaEliminaLogicamenteYAudita() {
        Pregunta pregunta = new Pregunta();
        pregunta.setId(9L);
        pregunta.setNombre("NOMBRE");
        pregunta.setEliminado(false);
        when(preguntasDAO.buscarPorId(9L)).thenReturn(pregunta);

        gestor.darBajaPregunta(9L, "DOCENTE");

        verify(preguntasDAO).eliminar(9L);
        verify(gestorAuditoria).registrarOperacion("DOCENTE", "Baja de pregunta: NOMBRE", "Pregunta");
    }

    @Test
    void darBajaOpcionRespuestaRechazaOpcionEnUso() {
        when(opcionDeRespuestaDAO.buscarPorId(5L)).thenReturn(opcionConItems(5L));
        when(opcionDeRespuestaDAO.estaEnUso(5L)).thenReturn(true);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darBajaOpcionRespuesta(5L, "DOCENTE"));

        assertEquals("La opción de respuesta OPCION está siendo usada en la base de datos y no puede eliminarse",
                excepcion.getMessage());
        verify(opcionDeRespuestaDAO, never()).eliminar(any());
    }

    @Test
    void darAltaOpcionRespuestaRechazaOrdenNoConsecutivo() {
        OpcionDeRespuestaDTO dto = new OpcionDeRespuestaDTO();
        dto.setNombre("OPCION");
        dto.setDescripcion("DESCRIPCION");
        dto.setItems(new ArrayList<>(List.of(item(1, "A"), item(3, "B"))));

        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> gestor.darAltaOpcionRespuesta(dto));

        assertEquals("El Orden de visualización debe ser consecutivo comenzando en 1",
                excepcion.getErrores().get(0));
    }

    private Factor factor(Long id) {
        Factor factor = new Factor();
        factor.setId(id);
        factor.setEliminado(false);
        return factor;
    }

    private OpcionDeRespuesta opcionConItems(Long id) {
        OpcionDeRespuesta opcion = new OpcionDeRespuesta();
        opcion.setId(id);
        opcion.setNombre("OPCION");
        opcion.setEliminado(false);
        opcion.agregarItem(new ItemOpcionDeRespuesta(1, "A"));
        opcion.agregarItem(new ItemOpcionDeRespuesta(2, "B"));
        return opcion;
    }

    private PreguntaDTO dtoPregunta(List<ItemRespuestaDTO> respuestas) {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setNombre("nombre");
        dto.setEnunciado("enunciado");
        dto.setIdFactor(1L);
        dto.setIdOpcionRespuesta(5L);
        dto.setRespuestas(new ArrayList<>(respuestas));
        return dto;
    }

    private ItemRespuestaDTO ponderado(Integer orden, Double ponderacion) {
        return new ItemRespuestaDTO(null, orden, null, ponderacion);
    }

    private ItemRespuestaDTO item(Integer orden, String descripcion) {
        return new ItemRespuestaDTO(null, orden, descripcion, null);
    }
}
