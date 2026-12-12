package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CandidatosDAO;
import com.utn.deso.tp.dao.CuestionarioDAO;
import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.dto.CuestionarioDTO;
import com.utn.deso.tp.dto.SesionDTO;
import com.utn.deso.tp.entidad.evaluarcandidatos.Cuestionario;
import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorAutenticacionTest {

    @Mock
    private UsuarioDAO usuarioDAO;

    @Mock
    private ServicioAutenticacionLDAP servicioAutenticacion;

    @Mock
    private CandidatosDAO candidatosDAO;

    @Mock
    private CuestionarioDAO cuestionarioDAO;

    @Mock
    private GestorCuestionarios gestorCuestionarios;

    private Instant ahora;
    private GestorAutenticacion gestor;

    @BeforeEach
    void setUp() {
        ahora = Instant.parse("2026-12-10T08:00:00Z");
        Clock reloj = Clock.fixed(ahora, ZoneOffset.UTC);
        gestor = new GestorAutenticacion(usuarioDAO, servicioAutenticacion, candidatosDAO, cuestionarioDAO,
                gestorCuestionarios, Duration.ofHours(8), reloj);
    }

    @Test
    void autenticarCandidatoDevuelveElCuestionarioConClaveCorrecta() {
        Candidato candidato = new Candidato();
        candidato.setNroCandidato("C001");
        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setClaveIngreso("ABC12345");
        CuestionarioDTO esperado = new CuestionarioDTO();
        when(candidatosDAO.buscarPorDocumento("DNI", "30111222")).thenReturn(candidato);
        when(cuestionarioDAO.buscarActivoPorCandidato("C001")).thenReturn(cuestionario);
        when(gestorCuestionarios.obtenerCuestionarioActivo("C001")).thenReturn(esperado);

        CuestionarioDTO resultado = gestor.autenticarCandidato("DNI", "30111222", "ABC12345");

        assertEquals(esperado, resultado);
    }

    @Test
    void autenticarCandidatoRechazaDocumentoInexistente() {
        when(candidatosDAO.buscarPorDocumento("DNI", "99999999")).thenReturn(null);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.autenticarCandidato("DNI", "99999999", "ABC12345"));

        assertEquals("Los datos ingresados no son válidos o no existe un cuestionario para el Candidato",
                excepcion.getMessage());
    }

    @Test
    void autenticarCandidatoRechazaClaveIncorrecta() {
        Candidato candidato = new Candidato();
        candidato.setNroCandidato("C001");
        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setClaveIngreso("ABC12345");
        when(candidatosDAO.buscarPorDocumento("DNI", "30111222")).thenReturn(candidato);
        when(cuestionarioDAO.buscarActivoPorCandidato("C001")).thenReturn(cuestionario);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.autenticarCandidato("DNI", "30111222", "XXXXXXXX"));

        assertEquals("Los datos ingresados no son válidos o no existe un cuestionario para el Candidato",
                excepcion.getMessage());
    }

    @Test
    void autenticarCandidatoRechazaCandidatoSinCuestionarioActivo() {
        Candidato candidato = new Candidato();
        candidato.setNroCandidato("C001");
        when(candidatosDAO.buscarPorDocumento("DNI", "30111222")).thenReturn(candidato);
        when(cuestionarioDAO.buscarActivoPorCandidato("C001")).thenReturn(null);

        assertThrows(ReglaNegocioException.class,
                () -> gestor.autenticarCandidato("DNI", "30111222", "ABC12345"));
    }

    @Test
    void iniciarSesionConDatosValidosDevuelveTokenVigente() {
        when(servicioAutenticacion.autenticar("DOCENTE", "clave")).thenReturn(true);
        when(usuarioDAO.buscarPorNombre("DOCENTE")).thenReturn(usuario("DOCENTE", "CONSULTOR"));

        SesionDTO sesion = gestor.iniciarSesion("docente", "clave");

        assertFalse(sesion.getToken().isBlank());
        assertTrue(gestor.validarSesion(sesion.getToken()));
        assertEquals("DOCENTE", sesion.getUsuario());
    }

    @Test
    void cerrarSesionInvalidaElToken() {
        when(servicioAutenticacion.autenticar("DOCENTE", "clave")).thenReturn(true);
        when(usuarioDAO.buscarPorNombre("DOCENTE")).thenReturn(usuario("DOCENTE", "CONSULTOR"));

        SesionDTO sesion = gestor.iniciarSesion("docente", "clave");
        assertTrue(gestor.validarSesion(sesion.getToken()));

        gestor.cerrarSesion(sesion.getToken());

        assertFalse(gestor.validarSesion(sesion.getToken()));
        assertNull(gestor.obtenerSesion(sesion.getToken()));
    }

    @Test
    void obtenerSesionDevuelveElUsuarioYElTipo() {
        when(servicioAutenticacion.autenticar("DOCENTE", "clave")).thenReturn(true);
        when(usuarioDAO.buscarPorNombre("DOCENTE")).thenReturn(usuario("DOCENTE", "CONSULTOR"));

        SesionDTO sesion = gestor.iniciarSesion("docente", "clave");

        assertEquals("DOCENTE", sesion.getUsuario());
        assertEquals("CONSULTOR", sesion.getTipoUsuario());
        assertEquals("CONSULTOR", gestor.obtenerSesion(sesion.getToken()).getTipoUsuario());
    }

    @Test
    void iniciarSesionConDatosInvalidosLanzaMensajeDeCU001() {
        when(servicioAutenticacion.autenticar("DOCENTE", "mal")).thenReturn(false);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.iniciarSesion("docente", "mal"));

        assertEquals("El usuario o la contraseña no son válidos", excepcion.getMessage());
    }

    @Test
    void validarSesionRechazaTokenInexistenteYNulo() {
        assertFalse(gestor.validarSesion("no-existe"));
        assertFalse(gestor.validarSesion(null));
        assertFalse(gestor.validarSesion(" "));
    }

    @Test
    void tokenDejaDeSerValidoCuandoSuVigenciaTermina() {
        when(servicioAutenticacion.autenticar("DOCENTE", "clave")).thenReturn(true);
        when(usuarioDAO.buscarPorNombre("DOCENTE")).thenReturn(usuario("DOCENTE", "CONSULTOR"));
        Instant[] momento = {ahora};
        Clock reloj = new Clock() {
            @Override
            public java.time.ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(java.time.ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return momento[0];
            }
        };
        GestorAutenticacion conReloj = new GestorAutenticacion(usuarioDAO, servicioAutenticacion,
                candidatosDAO, cuestionarioDAO, gestorCuestionarios, Duration.ofHours(8), reloj);
        String token = conReloj.iniciarSesion("docente", "clave").getToken();

        momento[0] = ahora.plus(Duration.ofHours(7).plusMinutes(59));
        assertTrue(conReloj.validarSesion(token));

        momento[0] = ahora.plus(Duration.ofHours(8));
        assertFalse(conReloj.validarSesion(token));
    }

    private Usuario usuario(String nombre, String tipo) {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombre);
        usuario.setTipoUsuario(tipo);
        return usuario;
    }
}
