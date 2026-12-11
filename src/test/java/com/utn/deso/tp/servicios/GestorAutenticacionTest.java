package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.UsuarioDAO;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorAutenticacionTest {

    @Mock
    private UsuarioDAO usuarioDAO;

    @Mock
    private ServicioAutenticacionLDAP servicioAutenticacion;

    private Instant ahora;
    private GestorAutenticacion gestor;

    @BeforeEach
    void setUp() {
        ahora = Instant.parse("2026-12-10T08:00:00Z");
        Clock reloj = Clock.fixed(ahora, ZoneOffset.UTC);
        gestor = new GestorAutenticacion(usuarioDAO, servicioAutenticacion, Duration.ofHours(8), reloj);
    }

    @Test
    void iniciarSesionConDatosValidosDevuelveTokenVigente() {
        when(servicioAutenticacion.autenticar("DOCENTE", "clave")).thenReturn(true);
        when(usuarioDAO.buscarPorNombre("DOCENTE")).thenReturn(new Usuario());

        String token = gestor.iniciarSesion("docente", "clave");

        assertFalse(token.isBlank());
        assertTrue(gestor.validarSesion(token));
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
        when(usuarioDAO.buscarPorNombre("DOCENTE")).thenReturn(new Usuario());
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
                Duration.ofHours(8), reloj);
        String token = conReloj.iniciarSesion("docente", "clave");

        momento[0] = ahora.plus(Duration.ofHours(7).plusMinutes(59));
        assertTrue(conReloj.validarSesion(token));

        momento[0] = ahora.plus(Duration.ofHours(8));
        assertFalse(conReloj.validarSesion(token));
    }
}
