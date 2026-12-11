package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.excepciones.ValidacionException;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import com.utn.deso.tp.servicios.GestorPreguntas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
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
        when(gestorAutenticacion.validarSesion("TOKEN")).thenReturn(true);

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
        when(gestorAutenticacion.validarSesion("TOKEN")).thenReturn(true);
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
    void bajaAuditaConElUsuarioRecibido() throws Exception {
        when(gestorAutenticacion.validarSesion("TOKEN")).thenReturn(true);

        mockMvc.perform(delete("/api/preguntas/9")
                        .param("usuario", "DOCENTE")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk());

        verify(gestorPreguntas).darBajaPregunta(9L, "DOCENTE");
    }
}
