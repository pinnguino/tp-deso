package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.FactorDTO;
import com.utn.deso.tp.dto.SesionDTO;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import com.utn.deso.tp.servicios.GestorFactores;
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
class ControladorFactoresTest {

    @Autowired
    private WebApplicationContext contexto;

    @MockitoBean
    private GestorFactores gestorFactores;

    @MockitoBean
    private GestorAutenticacion gestorAutenticacion;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void buscarDevuelveLosFactores() throws Exception {
        sesionActiva();
        when(gestorFactores.buscarFactores("COMPETENCIA", "FACTOR"))
                .thenReturn(List.of(new FactorDTO(1L, "F1", "FACTOR", "DESC", 1, "COMPETENCIA")));

        mockMvc.perform(get("/api/factores")
                        .param("competencia", "COMPETENCIA")
                        .param("nombre", "FACTOR")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nombre\":\"FACTOR\"")));
    }

    @Test
    void altaDevuelve201() throws Exception {
        sesionActiva();

        mockMvc.perform(post("/api/factores")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"F1\",\"nombre\":\"FACTOR\",\"descripcion\":\"DESC\","
                                + "\"nroOrden\":1,\"nombreCompetencia\":\"COMPETENCIA\"}"))
                .andExpect(status().isCreated());

        verify(gestorFactores).darAltaFactor(any(FactorDTO.class));
    }

    @Test
    void modificarDelegaEnElGestor() throws Exception {
        sesionActiva();

        mockMvc.perform(put("/api/factores")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nombre\":\"NUEVO\",\"descripcion\":\"DESC\","
                                + "\"nroOrden\":1,\"nombreCompetencia\":\"COMPETENCIA\"}"))
                .andExpect(status().isOk());

        verify(gestorFactores).modificarFactor(any(FactorDTO.class));
    }

    @Test
    void bajaUsaElUsuarioDeLaSesion() throws Exception {
        sesionActiva();

        mockMvc.perform(delete("/api/factores/1")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk());

        verify(gestorFactores).darBajaFactor(1L, "DOCENTE");
    }

    private void sesionActiva() {
        when(gestorAutenticacion.obtenerSesion("TOKEN"))
                .thenReturn(new SesionDTO("TOKEN", "DOCENTE", "CONSULTOR"));
    }
}
