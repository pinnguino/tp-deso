package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.PuestoCompetenciaDTO;
import com.utn.deso.tp.dto.PuestoDTO;
import com.utn.deso.tp.dto.SesionDTO;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import com.utn.deso.tp.servicios.GestorDePuestos;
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

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class ControladorPuestosTest {

    @Autowired
    private WebApplicationContext contexto;

    @MockitoBean
    private GestorDePuestos gestorDePuestos;

    @MockitoBean
    private GestorAutenticacion gestorAutenticacion;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void obtenerDevuelveElPuestoCompleto() throws Exception {
        sesionActiva();
        PuestoDTO dto = new PuestoDTO(1L, "P001", "ANALISTA", "DESC", "ACME",
                new ArrayList<>(List.of(new PuestoCompetenciaDTO(2L, "COMPETENCIA", 5.0))));
        when(gestorDePuestos.buscarPuestoPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/puestos/1")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nombrePuesto\":\"ANALISTA\"")))
                .andExpect(content().string(containsString("\"nombreCompetencia\":\"COMPETENCIA\"")));
    }

    @Test
    void modificarDelegaEnElGestor() throws Exception {
        sesionActiva();

        mockMvc.perform(put("/api/puestos")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"codigo\":\"P001\",\"nombrePuesto\":\"ANALISTA\","
                                + "\"descripcion\":\"DESC\",\"empresa\":\"ACME\",\"competencias\":[]}"))
                .andExpect(status().isOk());

        verify(gestorDePuestos).modificarPuesto(any(PuestoDTO.class));
    }

    @Test
    void bajaUsaElUsuarioDeLaSesion() throws Exception {
        sesionActiva();

        mockMvc.perform(delete("/api/puestos/1")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk());

        verify(gestorDePuestos).darBajaPuesto(1L, "DOCENTE");
    }

    private void sesionActiva() {
        when(gestorAutenticacion.obtenerSesion("TOKEN"))
                .thenReturn(new SesionDTO("TOKEN", "DOCENTE", "CONSULTOR"));
    }
}
