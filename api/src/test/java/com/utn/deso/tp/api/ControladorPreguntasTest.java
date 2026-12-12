package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.OpcionDeRespuestaDTO;
import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.dto.SesionDTO;
import com.utn.deso.tp.excepciones.ValidacionException;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import com.utn.deso.tp.servicios.GestorPreguntas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class ControladorPreguntasTest {

    @Autowired
    private WebApplicationContext contexto;

    @MockitoBean
    private GestorPreguntas gestorPreguntas;

    @MockitoBean
    private GestorAutenticacion gestorAutenticacion;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void altaConSesionActivaDevuelve201() throws Exception {
        sesionActiva();

        mockMvc.perform(post("/api/preguntas")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"P1\",\"enunciado\":\"¿Pregunta?\",\"idFactor\":1,"
                                + "\"idOpcionRespuesta\":2,\"respuestas\":[{\"orden\":1,\"ponderacion\":5.0},"
                                + "{\"orden\":2,\"ponderacion\":5.0}]}"))
                .andExpect(status().isCreated());

        verify(gestorPreguntas).darAltaPregunta(any(PreguntaDTO.class));
    }

    @Test
    void altaSinSesionActivaDevuelve401YNoLlegaAlGestor() throws Exception {
        mockMvc.perform(post("/api/preguntas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        verify(gestorPreguntas, never()).darAltaPregunta(any());
    }

    @Test
    void altaConDatosInvalidosDevuelve400ConTodosLosErrores() throws Exception {
        sesionActiva();
        doThrow(new ValidacionException(List.of("El campo Nombre de Pregunta es obligatorio",
                "Las ponderaciones de las respuestas deben sumar exactamente 10 puntos")))
                .when(gestorPreguntas).darAltaPregunta(any(PreguntaDTO.class));

        mockMvc.perform(post("/api/preguntas")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("El campo Nombre de Pregunta es obligatorio")))
                .andExpect(content().string(containsString(
                        "Las ponderaciones de las respuestas deben sumar exactamente 10 puntos")));
    }

    @Test
    void bajaAuditaConElUsuarioDeLaSesion() throws Exception {
        sesionActiva();

        mockMvc.perform(delete("/api/preguntas/9")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk());

        verify(gestorPreguntas).darBajaPregunta(9L, "DOCENTE");
    }

    @Test
    void buscarOpcionesDevuelveLaLista() throws Exception {
        sesionActiva();
        when(gestorPreguntas.buscarOpcionesRespuesta("ESC"))
                .thenReturn(List.of(new OpcionDeRespuestaDTO(5L, "ESCALA", "DESCRIPCION", List.of())));

        mockMvc.perform(get("/api/opciones-respuesta")
                        .param("nombre", "ESC")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nombre\":\"ESCALA\"")));
    }

    @Test
    void modificarOpcionDeRespuestaDelegaEnElGestor() throws Exception {
        sesionActiva();

        mockMvc.perform(put("/api/opciones-respuesta")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":5,\"descripcion\":\"NUEVA\",\"items\":[{\"orden\":1,"
                                + "\"descripcion\":\"NUNCA\"}]}"))
                .andExpect(status().isOk());

        verify(gestorPreguntas).modificarOpcionRespuesta(any(OpcionDeRespuestaDTO.class));
    }

    @Test
    void bajaOpcionAuditaConElUsuarioDeLaSesion() throws Exception {
        sesionActiva();

        mockMvc.perform(delete("/api/opciones-respuesta/5")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk());

        verify(gestorPreguntas).darBajaOpcionRespuesta(5L, "DOCENTE");
    }

    private void sesionActiva() {
        when(gestorAutenticacion.obtenerSesion("TOKEN"))
                .thenReturn(new SesionDTO("TOKEN", "DOCENTE", "CONSULTOR"));
    }
}
