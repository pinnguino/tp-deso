package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dao.OpcionDeRespuestaDAO;
import com.utn.deso.tp.dao.PreguntasDAO;
import com.utn.deso.tp.dto.ItemRespuestaDTO;
import com.utn.deso.tp.dto.OpcionDeRespuestaDTO;
import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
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

    @Test
    void buscarPreguntasFiltraEliminadasYMapeaCompetenciaYFactor() {
        Competencia competencia = new Competencia();
        competencia.setNombre("COMPETENCIA");
        Factor factor = factor(1L);
        factor.setNombre("FACTOR");
        factor.setCompetencia(competencia);
        Pregunta vigente = new Pregunta();
        vigente.setId(9L);
        vigente.setNombre("NOMBRE");
        vigente.setEnunciado("ENUNCIADO");
        vigente.setEliminado(false);
        vigente.setFactor(factor);
        Pregunta eliminada = new Pregunta();
        eliminada.setId(10L);
        eliminada.setNombre("OTRA");
        eliminada.setEliminado(true);
        eliminada.setFactor(factor);
        when(preguntasDAO.buscarPorCriterio("COMPETENCIA", "FACTOR", "NOMBRE"))
                .thenReturn(List.of(vigente, eliminada));

        List<PreguntaDTO> resultado = gestor.buscarPreguntas("COMPETENCIA", "FACTOR", "NOMBRE");

        assertEquals(1, resultado.size());
        assertEquals(9L, resultado.get(0).getId());
        assertEquals("COMPETENCIA", resultado.get(0).getNombreCompetencia());
        assertEquals("FACTOR", resultado.get(0).getNombreFactor());
    }

    @Test
    void buscarOpcionesRespuestaMapeaItemsYExcluyeEliminadas() {
        OpcionDeRespuesta vigente = opcionConItems(5L);
        OpcionDeRespuesta eliminada = opcionConItems(6L);
        eliminada.setEliminado(true);
        when(opcionDeRespuestaDAO.buscarPorCriterio("OPC")).thenReturn(List.of(vigente, eliminada));

        List<OpcionDeRespuestaDTO> resultado = gestor.buscarOpcionesRespuesta("OPC");

        assertEquals(1, resultado.size());
        assertEquals(5L, resultado.get(0).getId());
        assertEquals(2, resultado.get(0).getItems().size());
        assertEquals("A", resultado.get(0).getItems().get(0).getDescripcion());
    }

    @Test
    void modificarPreguntaActualizaDatosYRecargaItems() {
        Pregunta pregunta = new Pregunta();
        pregunta.setId(9L);
        pregunta.setNombre("VIEJO");
        pregunta.setEnunciado("VIEJO");
        pregunta.setEliminado(false);
        pregunta.setFactor(factor(1L));
        when(preguntasDAO.buscarPorId(9L)).thenReturn(pregunta);
        when(opcionDeRespuestaDAO.buscarPorId(5L)).thenReturn(opcionConItems(5L));
        when(preguntasDAO.existePregunta("NOMBRE", "ENUNCIADO", 1L, 9L)).thenReturn(false);
        PreguntaDTO dto = dtoPregunta(List.of(ponderado(1, 4.0), ponderado(2, 6.0)));
        dto.setId(9L);

        gestor.modificarPregunta(dto);

        verify(preguntasDAO).existePregunta("NOMBRE", "ENUNCIADO", 1L, 9L);
        verify(preguntasDAO).actualizar(pregunta);
        assertEquals("NOMBRE", pregunta.getNombre());
        assertEquals("ENUNCIADO", pregunta.getEnunciado());
        assertEquals(2, pregunta.getItems().size());
        assertEquals("A", pregunta.getItems().get(0).getDescripcion());
    }

    @Test
    void modificarOpcionRespuestaActualizaDescripcionesPorOrden() {
        OpcionDeRespuesta opcion = opcionConItems(5L);
        when(opcionDeRespuestaDAO.buscarPorId(5L)).thenReturn(opcion);
        OpcionDeRespuestaDTO dto = new OpcionDeRespuestaDTO();
        dto.setId(5L);
        dto.setDescripcion("NUEVA DESCRIPCION");
        dto.setItems(new ArrayList<>(List.of(item(1, "A1"), item(2, "B2"))));

        gestor.modificarOpcionRespuesta(dto);

        verify(opcionDeRespuestaDAO).actualizar(opcion);
        assertEquals("NUEVA DESCRIPCION", opcion.getDescripcion());
        assertEquals("A1", opcion.getItems().get(0).getDescripcion());
        assertEquals("B2", opcion.getItems().get(1).getDescripcion());
    }

    @Test
    void modificarOpcionRespuestaRechazaCambiarCantidadDeOpciones() {
        when(opcionDeRespuestaDAO.buscarPorId(5L)).thenReturn(opcionConItems(5L));
        OpcionDeRespuestaDTO dto = new OpcionDeRespuestaDTO();
        dto.setId(5L);
        dto.setDescripcion("DESCRIPCION");
        dto.setItems(new ArrayList<>(List.of(item(1, "A"))));

        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> gestor.modificarOpcionRespuesta(dto));

        assertEquals("No se pueden agregar ni quitar opciones de respuesta", excepcion.getErrores().get(0));
        verify(opcionDeRespuestaDAO, never()).actualizar(any());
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
