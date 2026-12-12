package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CandidatoAEvaluarDTO;
import com.utn.deso.tp.dto.CandidatoClaveDTO;
import com.utn.deso.tp.dto.EvaluacionResumenDTO;
import com.utn.deso.tp.dto.OrdenMeritoDTO;
import com.utn.deso.tp.dto.ReporteComparativoDTO;
import com.utn.deso.tp.dto.SesionDTO;
import com.utn.deso.tp.entidad.evaluarcandidatos.Evaluacion;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import com.utn.deso.tp.servicios.GestorEvaluacion;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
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
        sesionActiva();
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
        sesionActiva();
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
        sesionActiva();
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
        sesionActiva();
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

    @Test
    void listarEvaluacionesDevuelveElResumenDelPuesto() throws Exception {
        sesionActiva();
        when(gestorEvaluacion.listarEvaluaciones(3L))
                .thenReturn(List.of(new EvaluacionResumenDTO(7L, null, "archivo.xls", 3, 1)));

        mockMvc.perform(get("/api/evaluaciones")
                        .param("idPuesto", "3")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"cantidadCandidatos\":3")))
                .andExpect(content().string(containsString("\"cantidadCompletos\":1")));
    }

    @Test
    void reporteComparativoDevuelveElDto() throws Exception {
        sesionActiva();
        ReporteComparativoDTO reporte = new ReporteComparativoDTO();
        reporte.setNombrePuesto("DESARROLLADOR");
        reporte.setNombreCandidato("PEREZ, ANA");
        when(gestorEvaluacion.emitirReporteComparativo("C-1", 3L)).thenReturn(reporte);

        mockMvc.perform(get("/api/evaluaciones/reporte-comparativo")
                        .param("idPuesto", "3")
                        .param("nroCandidato", "C-1")
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nombreCandidato\":\"PEREZ, ANA\"")));
    }

    @Test
    void exportarClavesDevuelveElArchivo() throws Exception {
        sesionActiva();
        when(gestorEvaluacion.generarExcelClaves(eq(3L), any())).thenReturn(new byte[]{1, 2, 3});
        when(gestorEvaluacion.nombreArchivoExcel(3L)).thenReturn("2026-01-01-10-00-ANALISTA.xls");

        mockMvc.perform(post("/api/evaluaciones/exportar-claves")
                        .header("Authorization", "Bearer TOKEN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idPuesto\":3,\"claves\":[{\"nroCandidato\":\"C-1\","
                                + "\"claveIngreso\":\"ABCD1234\"}]}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"2026-01-01-10-00-ANALISTA.xls\""))
                .andExpect(content().bytes(new byte[]{1, 2, 3}));
    }

    private void sesionActiva() {
        when(gestorAutenticacion.obtenerSesion("TOKEN"))
                .thenReturn(new SesionDTO("TOKEN", "DOCENTE", "CONSULTOR"));
    }
}
