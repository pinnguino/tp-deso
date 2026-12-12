package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CompetenciaDTO;
import com.utn.deso.tp.dto.SesionDTO;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import com.utn.deso.tp.servicios.GestorCompetencias;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class ControladorCompetenciasTest {

    @Autowired
    private WebApplicationContext contexto;

    @MockitoBean
    private GestorCompetencias gestorCompetencias;

    @MockitoBean
    private GestorAutenticacion gestorAutenticacion;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void modificarDelegaEnElGestor() throws Exception {
        sesionActiva();

        mockMvc.perform(put("/api/competencias")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nombre\":\"NUEVA\",\"descripcion\":\"DESC\"}"))
                .andExpect(status().isOk());

        verify(gestorCompetencias).modificarCompetencia(any(CompetenciaDTO.class));
    }

    @Test
    void bajaUsaElUsuarioDeLaSesion() throws Exception {
        sesionActiva();

        mockMvc.perform(delete("/api/competencias/1")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk());

        verify(gestorCompetencias).darBajaCompetencia(1L, "DOCENTE");
    }

    private void sesionActiva() {
        when(gestorAutenticacion.obtenerSesion("TOKEN"))
                .thenReturn(new SesionDTO("TOKEN", "DOCENTE", "CONSULTOR"));
    }
}
