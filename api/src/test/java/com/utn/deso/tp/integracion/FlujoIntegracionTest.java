package com.utn.deso.tp.integracion;

import com.utn.deso.tp.dao.CandidatosDAO;
import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dao.OpcionDeRespuestaDAO;
import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.dto.CompetenciaDTO;
import com.utn.deso.tp.dto.FactorDTO;
import com.utn.deso.tp.dto.ItemRespuestaDTO;
import com.utn.deso.tp.dto.OpcionDeRespuestaDTO;
import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.dto.ResultadoImportacionDTO;
import com.utn.deso.tp.entidad.competencias.Factor;
import com.utn.deso.tp.entidad.preguntas.OpcionDeRespuesta;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import com.utn.deso.tp.servicios.GestorCandidatos;
import com.utn.deso.tp.servicios.GestorCompetencias;
import com.utn.deso.tp.servicios.GestorFactores;
import com.utn.deso.tp.servicios.GestorPreguntas;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de integración con H2: cada test corre en una transacción que se revierte al terminar.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FlujoIntegracionTest {

    @Autowired
    private GestorCompetencias gestorCompetencias;

    @Autowired
    private GestorFactores gestorFactores;

    @Autowired
    private GestorPreguntas gestorPreguntas;

    @Autowired
    private GestorCandidatos gestorCandidatos;

    @Autowired
    private GestorAutenticacion gestorAutenticacion;

    @Autowired
    private FactorDAO factorDAO;

    @Autowired
    private OpcionDeRespuestaDAO opcionDeRespuestaDAO;

    @Autowired
    private CandidatosDAO candidatosDAO;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private EntityManager em;

    @TempDir
    Path directorio;

    @Test
    void competenciaFactorPreguntaYOpcionSePersistenYSeLeen() {
        crearCompetencia("C1", "COMPETENCIA");
        gestorFactores.darAltaFactor(factorDto("F1", "FACTOR", 1, "COMPETENCIA"));
        crearOpcion("OPCION", "A", "B");
        Factor factor = factorDAO.buscarPorCriterio("COMPETENCIA", "FACTOR").get(0);
        OpcionDeRespuesta opcion = opcionDeRespuestaDAO.buscarPorCriterio("OPCION").get(0);

        gestorPreguntas.darAltaPregunta(preguntaDto(factor.getId(), opcion.getId(), "PREG", 4.0, 6.0));

        List<PreguntaDTO> preguntas = gestorPreguntas.buscarPreguntas("COMPETENCIA", "FACTOR", "PREG");
        assertEquals(1, preguntas.size());
        assertEquals("A", preguntas.get(0).getRespuestas().get(0).getDescripcion());
        assertEquals(6.0, preguntas.get(0).getRespuestas().get(1).getPonderacion());
    }

    @Test
    void bajaDeCompetenciaQueNoEstaEnUsoGeneraRegistroDeAuditoria() {
        crearUsuario("DOCENTE", "clave-prueba");
        crearCompetencia("C2", "COMPETENCIA SIN USO");

        Long idCompetencia = ((Number) em.createQuery(
                        "SELECT c.id FROM Competencia c WHERE c.nombre = :nombre")
                .setParameter("nombre", "COMPETENCIA SIN USO")
                .getSingleResult()).longValue();
        gestorCompetencias.darBajaCompetencia(idCompetencia, "DOCENTE");

        Long registros = em.createQuery(
                        "SELECT COUNT(r) FROM RegistroAuditoria r WHERE r.entidadAfectada = 'Competencia'", Long.class)
                .getSingleResult();
        assertEquals(1L, registros);
    }

    @Test
    void bajaDeCompetenciaEnUsoEsRechazada() {
        crearUsuario("DOCENTE", "clave-prueba");
        crearCompetencia("C3", "COMPETENCIA USADA");
        gestorFactores.darAltaFactor(factorDto("F2", "FACTOR USADO", 1, "COMPETENCIA USADA"));
        Long idCompetencia = ((Number) em.createQuery(
                        "SELECT c.id FROM Competencia c WHERE c.nombre = :nombre")
                .setParameter("nombre", "COMPETENCIA USADA")
                .getSingleResult()).longValue();

        assertThrows(ReglaNegocioException.class,
                () -> gestorCompetencias.darBajaCompetencia(idCompetencia, "DOCENTE"));
    }

    @Test
    void importarCandidatosYLuegoBuscarPorDocumento() throws Exception {
        Path archivo = directorio.resolve("candidatos.csv");
        Files.write(archivo, String.join("\n",
                "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;"
                        + "Nacionalidad;Email;Escolaridad;Eliminado",
                "C900;PEREZ;JUAN;30999888;DNI;1985-05-12;M;ARGENTINA;juan@example.com;UNIVERSITARIO;False")
                .getBytes(StandardCharsets.UTF_8));

        ResultadoImportacionDTO resultado = gestorCandidatos.importarCandidatos(archivo.toString());

        assertEquals(1, resultado.getCandidatosCreados());
        assertNotNull(candidatosDAO.buscarPorDocumento("DNI", "30999888"));
    }

    @Test
    void loginValidoCreaSesionYLoginInvalidoEsRechazado() {
        crearUsuario("KKERKE", "clave-prueba");

        String token = gestorAutenticacion.iniciarSesion("kkerke", "clave-prueba").getToken();

        assertTrue(gestorAutenticacion.validarSesion(token));
        assertThrows(ReglaNegocioException.class,
                () -> gestorAutenticacion.iniciarSesion("kkerke", "otra-clave"));
    }

    @Test
    void laContraseniaSeGuardaComoHash() {
        crearUsuario("FDEIBE", "clave-prueba");

        Usuario usuario = usuarioDAO.buscarPorNombre("FDEIBE");

        assertFalse(usuario.getContraseniaHash().contains("clave-prueba"));
        assertTrue(new BCryptPasswordEncoder().matches("clave-prueba", usuario.getContraseniaHash()));
    }

    private void crearCompetencia(String codigo, String nombre) {
        CompetenciaDTO dto = new CompetenciaDTO();
        dto.setCodigo(codigo);
        dto.setNombre(nombre);
        dto.setDescripcion("DESCRIPCION");
        gestorCompetencias.darAltaCompetencia(dto);
    }

    private void crearOpcion(String nombre, String... descripciones) {
        OpcionDeRespuestaDTO dto = new OpcionDeRespuestaDTO();
        dto.setNombre(nombre);
        dto.setDescripcion("DESCRIPCION");
        List<ItemRespuestaDTO> items = new ArrayList<>();
        for (int i = 0; i < descripciones.length; i++) {
            items.add(new ItemRespuestaDTO(null, i + 1, descripciones[i], null));
        }
        dto.setItems(items);
        gestorPreguntas.darAltaOpcionRespuesta(dto);
    }

    private void crearUsuario(String nombre, String clave) {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombre);
        usuario.setTipoUsuario("CONSULTOR");
        usuario.setContraseniaHash(new BCryptPasswordEncoder().encode(clave));
        usuarioDAO.guardar(usuario);
    }

    private FactorDTO factorDto(String codigo, String nombre, Integer orden, String competencia) {
        FactorDTO dto = new FactorDTO();
        dto.setCodigo(codigo);
        dto.setNombre(nombre);
        dto.setDescripcion("DESCRIPCION");
        dto.setNroOrden(orden);
        dto.setNombreCompetencia(competencia);
        return dto;
    }

    private PreguntaDTO preguntaDto(Long idFactor, Long idOpcion, String nombre, double p1, double p2) {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setNombre(nombre);
        dto.setEnunciado("ENUNCIADO");
        dto.setIdFactor(idFactor);
        dto.setIdOpcionRespuesta(idOpcion);
        dto.setRespuestas(new ArrayList<>(List.of(
                new ItemRespuestaDTO(null, 1, null, p1),
                new ItemRespuestaDTO(null, 2, null, p2))));
        return dto;
    }
}
