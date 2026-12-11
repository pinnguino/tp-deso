package com.utn.deso.tp.api;

import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dao.OpcionDeRespuestaDAO;
import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Flujo de la API sobre la base H2: login real (usuario con hash BCrypt), carga de competencia, factor, opción de
 * respuesta y pregunta, importación de candidatos y control de sesión.
 */
@SpringBootTest
@Transactional
class FlujoApiIntegracionTest {

    private static final Pattern PATRON_TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private FactorDAO factorDAO;

    @Autowired
    private OpcionDeRespuestaDAO opcionDeRespuestaDAO;

    @TempDir
    private Path carpetaTemporal;

    private MockMvc mockMvc;

    private String token;

    @BeforeEach
    void iniciarSesion() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();

        if (usuarioDAO.buscarPorNombre("DOCENTE") == null) {
            Usuario usuario = new Usuario();
            usuario.setNombreUsuario("DOCENTE");
            usuario.setTipoUsuario("CONSULTOR");
            usuario.setContraseniaHash(new BCryptPasswordEncoder().encode("clave"));
            usuarioDAO.guardar(usuario);
        }

        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"DOCENTE\",\"contrasenia\":\"clave\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        Matcher matcher = PATRON_TOKEN.matcher(respuesta);
        token = matcher.find() ? matcher.group(1) : "";
    }

    @Test
    void cargaCompetenciaFactorOpcionYPreguntaYLasDevuelvePorLaApi() throws Exception {
        mockMvc.perform(post("/api/competencias")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"C1\",\"nombre\":\"TRABAJO EN EQUIPO\","
                                + "\"descripcion\":\"TRABAJO CON OTROS\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/factores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"F1\",\"nombre\":\"COMUNICACION\",\"descripcion\":\"COMUNICACION EFECTIVA\","
                                + "\"nroOrden\":1,\"nombreCompetencia\":\"TRABAJO EN EQUIPO\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/opciones-respuesta")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"ESCALA\",\"descripcion\":\"ESCALA DE FRECUENCIA\","
                                + "\"items\":[{\"orden\":1,\"descripcion\":\"NUNCA\"},"
                                + "{\"orden\":2,\"descripcion\":\"SIEMPRE\"}]}"))
                .andExpect(status().isCreated());

        Long idFactor = factorDAO.buscarPorCriterio(null, "COMUNICACION").get(0).getId();
        Long idOpcion = opcionDeRespuestaDAO.buscarPorCriterio("ESCALA").get(0).getId();

        mockMvc.perform(post("/api/preguntas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"P1\",\"enunciado\":\"¿TRABAJA EN EQUIPO?\",\"idFactor\":" + idFactor
                                + ",\"idOpcionRespuesta\":" + idOpcion
                                + ",\"respuestas\":[{\"orden\":1,\"ponderacion\":4.0},"
                                + "{\"orden\":2,\"ponderacion\":6.0}]}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/preguntas")
                        .param("factor", "COMUNICACION")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nombre\":\"P1\"")))
                .andExpect(content().string(containsString("\"nombreCompetencia\":\"TRABAJO EN EQUIPO\"")));
    }

    @Test
    void importaCandidatosDesdeUnArchivoCsv() throws Exception {
        Path archivo = carpetaTemporal.resolve("candidatos.csv");
        Files.writeString(archivo,
                "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado\n"
                        + "C-1;PEREZ;ANA;30111222;DNI;1990-05-10;M;ARGENTINA;ana@test.com;UNIVERSITARIO;false\n",
                StandardCharsets.UTF_8);

        String ruta = archivo.toAbsolutePath().toString().replace("\\", "\\\\");
        mockMvc.perform(post("/api/candidatos/importar")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rutaArchivo\":\"" + ruta + "\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"candidatosCreados\":1")));

        mockMvc.perform(get("/api/candidatos")
                        .param("nroCandidato", "C-1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"apellido\":\"PEREZ\"")));
    }

    @Test
    void sinSesionActivaLaApiDevuelve401() throws Exception {
        mockMvc.perform(get("/api/preguntas"))
                .andExpect(status().isUnauthorized());
    }
}
