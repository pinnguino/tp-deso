package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CandidatoAEvaluarDTO;
import com.utn.deso.tp.dto.CandidatoClaveDTO;
import com.utn.deso.tp.dto.OrdenMeritoDTO;
import com.utn.deso.tp.entidad.evaluarcandidatos.Evaluacion;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import com.utn.deso.tp.servicios.GestorEvaluacion;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ControladorEvaluacionTest {

    @Autowired
    private WebApplicationContext contexto;

    @MockitoBean
    private GestorEvaluacion gestorEvaluacion;

    @MockitoBean
    private GestorAutenticacion gestorAutenticacion;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void validarCuestionariosDevuelveLosCandidatosConSuHabilitacion() throws Exception {
        when(gestorAutenticacion.validarSesion("TOKEN")).thenReturn(true);
        CandidatoAEvaluarDTO candidato = new CandidatoAEvaluarDTO("C-1", "PEREZ", "ANA", "DNI", "30111222", true);
        when(gestorEvaluacion.validarCuestionariosActivos(any())).thenReturn(List.of(candidato));

        mockMvc.perform(post("/api/evaluaciones/validar-cuestionarios")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"nroCandidato\":\"C-1\"}]"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nroCandidato\":\"C-1\"")))
                .andExpect(content().string(containsString("\"habilitado\":true")));
    }

    @Test
    void generarClavesDevuelveLasClavesDeLosCandidatos() throws Exception {
        when(gestorAutenticacion.validarSesion("TOKEN")).thenReturn(true);
        when(gestorEvaluacion.generarClaves(any()))
                .thenReturn(List.of(new CandidatoClaveDTO("C-1", "PEREZ", "ANA", "DNI", "30111222", "ABCD1234")));

        mockMvc.perform(post("/api/evaluaciones/claves")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"nroCandidato\":\"C-1\"}]"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"claveIngreso\":\"ABCD1234\"")));
    }

    @Test
    void generarEvaluacionDevuelve201ConElIdentificador() throws Exception {
        when(gestorAutenticacion.validarSesion("TOKEN")).thenReturn(true);
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setId(7L);
        when(gestorEvaluacion.generarEvaluacion(eq(3L), any())).thenReturn(evaluacion);

        mockMvc.perform(post("/api/evaluaciones")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idPuesto\":3,\"claves\":[{\"nroCandidato\":\"C-1\","
                                + "\"claveIngreso\":\"ABCD1234\"}]}"))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("\"idEvaluacion\":7")));
    }

    @Test
    void ordenDeMeritoDevuelveElReporte() throws Exception {
        when(gestorAutenticacion.validarSesion("TOKEN")).thenReturn(true);
        OrdenMeritoDTO orden = new OrdenMeritoDTO();
        orden.setNombrePuesto("DESARROLLADOR");
        orden.setEmpresa("CAPITAL HUMANO");
        when(gestorEvaluacion.emitirOrdenDeMerito(eq(3L), any())).thenReturn(orden);

        mockMvc.perform(post("/api/evaluaciones/orden-merito")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idPuesto\":3,\"idsEvaluaciones\":[7]}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nombrePuesto\":\"DESARROLLADOR\"")))
                .andExpect(content().string(containsString("\"empresa\":\"CAPITAL HUMANO\"")));
    }
}
