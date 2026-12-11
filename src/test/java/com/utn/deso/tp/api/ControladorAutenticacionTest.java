package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CuestionarioDTO;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ControladorAutenticacionTest {

    @Autowired
    private WebApplicationContext contexto;

    @MockitoBean
    private GestorAutenticacion gestorAutenticacion;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void loginConDatosValidosDevuelveElToken() throws Exception {
        when(gestorAutenticacion.iniciarSesion("DOCENTE", "clave")).thenReturn("TOKEN");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"DOCENTE\",\"contrasenia\":\"clave\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"token\":\"TOKEN\"")));
    }

    @Test
    void loginInvalidoDevuelve401ConElMensajeDeCU001() throws Exception {
        when(gestorAutenticacion.iniciarSesion("DOCENTE", "mala"))
                .thenThrow(new ReglaNegocioException("El usuario o la contraseña no son válidos"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"DOCENTE\",\"contrasenia\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("El usuario o la contraseña no son válidos")));
    }

    @Test
    void candidatoValidoRecibeSuCuestionario() throws Exception {
        CuestionarioDTO cuestionario = new CuestionarioDTO();
        cuestionario.setIdCuestionario(5L);
        when(gestorAutenticacion.autenticarCandidato("DNI", "30111222", "CLAVE1234"))
                .thenReturn(cuestionario);

        mockMvc.perform(post("/api/auth/candidato")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipoDocumento\":\"DNI\",\"nroDocumento\":\"30111222\",\"clave\":\"CLAVE1234\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"idCuestionario\":5")));
    }
}
