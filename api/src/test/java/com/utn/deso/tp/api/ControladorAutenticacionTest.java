package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CuestionarioDTO;
import com.utn.deso.tp.dto.SesionDTO;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.servicios.GestorAutenticacion;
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

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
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
    void loginConDatosValidosDevuelveElTokenYElTipoDeUsuario() throws Exception {
        when(gestorAutenticacion.iniciarSesion("DOCENTE", "clave"))
                .thenReturn(new SesionDTO("TOKEN", "DOCENTE", "CONSULTOR"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"DOCENTE\",\"contrasenia\":\"clave\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"token\":\"TOKEN\"")))
                .andExpect(content().string(containsString("\"usuario\":\"DOCENTE\"")))
                .andExpect(content().string(containsString("\"tipoUsuario\":\"CONSULTOR\"")));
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
    void sesionVigenteDevuelveLosDatosDelUsuario() throws Exception {
        when(gestorAutenticacion.obtenerSesion("TOKEN"))
                .thenReturn(new SesionDTO("TOKEN", "DOCENTE", "CONSULTOR"));

        mockMvc.perform(get("/api/auth/sesion")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"tipoUsuario\":\"CONSULTOR\"")));
    }

    @Test
    void sesionInexistenteDevuelve401() throws Exception {
        when(gestorAutenticacion.obtenerSesion("TOKEN")).thenReturn(null);

        mockMvc.perform(get("/api/auth/sesion")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutCierraLaSesion() throws Exception {
        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isNoContent());

        verify(gestorAutenticacion).cerrarSesion("TOKEN");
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
