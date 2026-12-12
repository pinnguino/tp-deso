package com.utn.deso.tp.api;

import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dao.OpcionDeRespuestaDAO;
import com.utn.deso.tp.dao.PuestoDAO;
import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Flujo de la API sobre la base H2: login real (usuario con hash BCrypt), carga de competencia, factor, opción de
 * respuesta y pregunta, importación de candidatos y control de sesión.
 */
@SpringBootTest
@ActiveProfiles("test")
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

    @Autowired
    private CompetenciaDAO competenciaDAO;

    @Autowired
    private PuestoDAO puestoDAO;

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
    void flujoDeCargaYConsultaDeLosEndpointsNuevos() throws Exception {
        mockMvc.perform(post("/api/empresas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"razonSocial\":\"EMPRESA API\",\"cuit\":\"30-99999999-9\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/competencias")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"CAPI\",\"nombre\":\"COMPETENCIA API\","
                                + "\"descripcion\":\"DESCRIPCION\",\"tipo\":\"ACTITUDINAL\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/factores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"FAPI\",\"nombre\":\"FACTOR API\","
                                + "\"descripcion\":\"DESCRIPCION\",\"nroOrden\":1,"
                                + "\"nombreCompetencia\":\"COMPETENCIA API\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/opciones-respuesta")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"ESCALA API\",\"descripcion\":\"DESCRIPCION\","
                                + "\"items\":[{\"orden\":1,\"descripcion\":\"NUNCA\"},"
                                + "{\"orden\":2,\"descripcion\":\"SIEMPRE\"}]}"))
                .andExpect(status().isCreated());

        Long idFactor = factorDAO.buscarPorCriterio("COMPETENCIA API", "FACTOR API").get(0).getId();
        Long idOpcion = opcionDeRespuestaDAO.buscarPorCriterio("ESCALA API").get(0).getId();
        mockMvc.perform(post("/api/preguntas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"PAPI\",\"enunciado\":\"PREGUNTA API\",\"idFactor\":" + idFactor
                                + ",\"idOpcionRespuesta\":" + idOpcion
                                + ",\"respuestas\":[{\"orden\":1,\"ponderacion\":4.0},"
                                + "{\"orden\":2,\"ponderacion\":6.0}]}"))
                .andExpect(status().isCreated());

        Long idCompetencia = competenciaDAO.buscarPorCriterio("COMPETENCIA API").get(0).getId();
        mockMvc.perform(post("/api/puestos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"PAPI\",\"nombrePuesto\":\"PUESTO API\","
                                + "\"descripcion\":\"DESCRIPCION\",\"empresa\":\"EMPRESA API\","
                                + "\"competencias\":[{\"idCompetencia\":" + idCompetencia
                                + ",\"ponderacionRequerida\":5.0}]}"))
                .andExpect(status().isCreated());

        Long idPuesto = puestoDAO.listarTodos().stream()
                .filter(puesto -> "PAPI".equals(puesto.getCodigo()))
                .findFirst()
                .orElseThrow()
                .getId();

        mockMvc.perform(get("/api/factores")
                        .param("competencia", "COMPETENCIA API")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nombre\":\"FACTOR API\"")));

        mockMvc.perform(get("/api/opciones-respuesta")
                        .param("nombre", "ESCALA API")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nombre\":\"ESCALA API\"")));

        mockMvc.perform(get("/api/puestos/" + idPuesto)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"nombreCompetencia\":\"COMPETENCIA API\"")));

        mockMvc.perform(get("/api/evaluaciones")
                        .param("idPuesto", idPuesto.toString())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        MockMultipartFile archivo = new MockMultipartFile("archivo", "candidatos.csv", "text/csv",
                ("Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;"
                        + "Nacionalidad;Email;Escolaridad;Eliminado\n"
                        + "CAPI;LOPEZ;ANA;30888777;DNI;1990-01-01;M;ARGENTINA;ana@test.com;UNIVERSITARIO;false\n")
                        .getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/candidatos/importar-archivo")
                        .file(archivo)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"candidatosCreados\":1")));
    }

    @Test
    void sinSesionActivaLaApiDevuelve401() throws Exception {
        mockMvc.perform(get("/api/preguntas"))
                .andExpect(status().isUnauthorized());
    }
}
