package com.utn.deso.tp.integracion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dao.OpcionDeRespuestaDAO;
import com.utn.deso.tp.dao.PuestoDAO;
import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de flujo completo sobre la API: alta de datos, importación, evaluación, cuestionario y orden de mérito.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FlujoCompletoTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private CompetenciaDAO competenciaDAO;

    @Autowired
    private FactorDAO factorDAO;

    @Autowired
    private OpcionDeRespuestaDAO opcionDeRespuestaDAO;

    @Autowired
    private PuestoDAO puestoDAO;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    private String token;

    @BeforeEach
    void prepararSesion() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        if (usuarioDAO.buscarPorNombre("DOCENTE") == null) {
            Usuario usuario = new Usuario();
            usuario.setNombreUsuario("DOCENTE");
            usuario.setTipoUsuario("CONSULTOR");
            usuario.setContraseniaHash(new BCryptPasswordEncoder().encode("clave"));
            usuarioDAO.guardar(usuario);
        }
        String login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"DOCENTE\",\"contrasenia\":\"clave\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        token = objectMapper.readTree(login).get("token").asText();
    }

    @Test
    void flujoCompletoHastaElOrdenDeMerito() throws Exception {
        postJson("/api/empresas",
                "{\"razonSocial\":\"EMPRESA E2E\",\"cuit\":\"30-77777777-7\"}", 201);
        postJson("/api/competencias",
                "{\"codigo\":\"CE2E\",\"nombre\":\"COMPETENCIA E2E\",\"descripcion\":\"DESCRIPCION\","
                        + "\"tipo\":\"ACTITUDINAL\"}", 201);

        Long idCompetencia = competenciaDAO.buscarPorCriterio("COMPETENCIA E2E").get(0).getId();
        postJson("/api/factores",
                "{\"codigo\":\"FE2E\",\"nombre\":\"FACTOR E2E\",\"descripcion\":\"DESCRIPCION\","
                        + "\"nroOrden\":1,\"nombreCompetencia\":\"COMPETENCIA E2E\"}", 201);

        Long idFactor = factorDAO.buscarPorCriterio("COMPETENCIA E2E", "FACTOR E2E").get(0).getId();
        postJson("/api/opciones-respuesta",
                "{\"nombre\":\"ESCALA E2E\",\"descripcion\":\"DESCRIPCION\","
                        + "\"items\":[{\"orden\":1,\"descripcion\":\"A\"},{\"orden\":2,\"descripcion\":\"B\"}]}", 201);

        Long idOpcion = opcionDeRespuestaDAO.buscarPorCriterio("ESCALA E2E").get(0).getId();
        for (int i = 1; i <= 2; i++) {
            postJson("/api/preguntas",
                    "{\"nombre\":\"PE2E-" + i + "\",\"enunciado\":\"PREGUNTA E2E " + i + "\","
                            + "\"idFactor\":" + idFactor + ",\"idOpcionRespuesta\":" + idOpcion + ","
                            + "\"respuestas\":[{\"orden\":1,\"ponderacion\":4.0},"
                            + "{\"orden\":2,\"ponderacion\":6.0}]}", 201);
        }

        postJson("/api/puestos",
                "{\"codigo\":\"PE2E\",\"nombrePuesto\":\"PUESTO E2E\",\"descripcion\":\"DESCRIPCION\","
                        + "\"empresa\":\"EMPRESA E2E\",\"competencias\":[{\"idCompetencia\":" + idCompetencia
                        + ",\"ponderacionRequerida\":0.0}]}", 201);
        Long idPuesto = puestoDAO.listarTodos().stream()
                .filter(puesto -> "PE2E".equals(puesto.getCodigo()))
                .findFirst()
                .orElseThrow()
                .getId();

        MockMultipartFile archivo = new MockMultipartFile("archivo", "candidatos.csv", "text/csv",
                ("Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;"
                        + "Nacionalidad;Email;Escolaridad;Eliminado\n"
                        + "CE2E;E2E;ANA;30999000;DNI;1990-01-01;M;ARGENTINA;ana@e2e.com;UNIVERSITARIO;false\n")
                        .getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/candidatos/importar-archivo")
                        .file(archivo)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        String validar = postJson("/api/evaluaciones/validar-cuestionarios",
                "[{\"nroCandidato\":\"CE2E\",\"apellido\":\"E2E\",\"nombre\":\"ANA\","
                        + "\"tipoDocumento\":\"DNI\",\"nroDocumento\":\"30999000\"}]", 200);
        assertTrue(objectMapper.readTree(validar).get(0).get("habilitado").asBoolean());

        String claves = postJson("/api/evaluaciones/claves",
                "[{\"nroCandidato\":\"CE2E\",\"apellido\":\"E2E\",\"nombre\":\"ANA\","
                        + "\"tipoDocumento\":\"DNI\",\"nroDocumento\":\"30999000\"}]", 200);
        String clave = objectMapper.readTree(claves).get(0).get("claveIngreso").asText();

        String evaluacion = postJson("/api/evaluaciones",
                "{\"idPuesto\":" + idPuesto + ",\"claves\":[{\"nroCandidato\":\"CE2E\","
                        + "\"apellido\":\"E2E\",\"nombre\":\"ANA\",\"tipoDocumento\":\"DNI\","
                        + "\"nroDocumento\":\"30999000\",\"claveIngreso\":\"" + clave + "\"}]}", 201);
        Long idEvaluacion = objectMapper.readTree(evaluacion).get("idEvaluacion").asLong();

        String loginCandidato = postJson("/api/auth/candidato",
                "{\"tipoDocumento\":\"DNI\",\"nroDocumento\":\"30999000\",\"clave\":\"" + clave + "\"}", 200);
        long idCuestionario = objectMapper.readTree(loginCandidato).get("idCuestionario").asLong();

        String iniciar = mockMvc.perform(post("/api/cuestionarios/" + idCuestionario + "/iniciar"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode bloque = objectMapper.readTree(iniciar);

        for (int intento = 0; intento < 10 && !"COMPLETO".equals(bloque.get("estado").asText()); intento++) {
            ObjectNode respuestas = objectMapper.createObjectNode();
            for (JsonNode pregunta : bloque.get("preguntas")) {
                respuestas.put(pregunta.get("id").asText(),
                        pregunta.get("respuestas").get(0).get("id").asLong());
            }
            String siguiente = mockMvc.perform(put("/api/cuestionarios/" + idCuestionario + "/respuestas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(respuestas)))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
            bloque = objectMapper.readTree(siguiente);
        }
        assertEquals("COMPLETO", bloque.get("estado").asText());

        String orden = postJson("/api/evaluaciones/orden-merito",
                "{\"idPuesto\":" + idPuesto + ",\"idsEvaluaciones\":[" + idEvaluacion + "]}", 200);
        JsonNode ordenJson = objectMapper.readTree(orden);
        assertEquals(1, ordenJson.get("candidatosAprobados").size());

        mockMvc.perform(get("/api/evaluaciones/reporte-comparativo")
                        .param("idPuesto", idPuesto.toString())
                        .param("nroCandidato", "CE2E")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/evaluaciones/exportar-claves")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idPuesto\":" + idPuesto + ",\"claves\":[{\"nroCandidato\":\"CE2E\","
                                + "\"apellido\":\"E2E\",\"nombre\":\"ANA\",\"tipoDocumento\":\"DNI\","
                                + "\"nroDocumento\":\"30999000\",\"claveIngreso\":\"" + clave + "\"}]}"))
                .andExpect(status().isOk());
    }

    private String postJson(String ruta, String cuerpo, int estadoEsperado) throws Exception {
        return mockMvc.perform(post(ruta)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().is(estadoEsperado))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }
}
