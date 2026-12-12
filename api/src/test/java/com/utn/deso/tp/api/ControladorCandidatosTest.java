package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.ResultadoImportacionDTO;
import com.utn.deso.tp.dto.SesionDTO;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import com.utn.deso.tp.servicios.GestorCandidatos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class ControladorCandidatosTest {

    @Autowired
    private WebApplicationContext contexto;

    @MockitoBean
    private GestorCandidatos gestorCandidatos;

    @MockitoBean
    private GestorAutenticacion gestorAutenticacion;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void importarArchivoUsaElMultipartYDevuelveElResultado() throws Exception {
        when(gestorAutenticacion.obtenerSesion("TOKEN"))
                .thenReturn(new SesionDTO("TOKEN", "DOCENTE", "CONSULTOR"));
        when(gestorCandidatos.importarCandidatos(any(InputStream.class)))
                .thenReturn(new ResultadoImportacionDTO(1, 0, 0));
        MockMultipartFile archivo = new MockMultipartFile("archivo", "candidatos.csv",
                "text/csv", "contenido".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/candidatos/importar-archivo")
                        .file(archivo)
                        .header("Authorization", "Bearer TOKEN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"candidatosCreados\":1")));
    }
}
