package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GestorAutenticacion {

    private static final String MENSAJE_USUARIO_INVALIDO = "El usuario o la contraseña no son válidos";
    private static final int BYTES_TOKEN = 32;

    private final UsuarioDAO usuarioDAO;
    private final ServicioAutenticacionLDAP servicioAutenticacionLDAP;
    private final Duration duracionSesion;
    private final Clock reloj;
    private final SecureRandom aleatorio = new SecureRandom();

    /** Clave: hash SHA-256 del token. Valor: instante de vencimiento. Solo en memoria. */
    private final Map<String, Instant> sesiones = new ConcurrentHashMap<>();

    @Autowired
    public GestorAutenticacion(UsuarioDAO usuarioDAO, ServicioAutenticacionLDAP servicioAutenticacionLDAP,
                               @Value("${app.sesion.duracion-horas:8}") long duracionHoras) {
        this(usuarioDAO, servicioAutenticacionLDAP, Duration.ofHours(duracionHoras), Clock.systemDefaultZone());
    }

    GestorAutenticacion(UsuarioDAO usuarioDAO, ServicioAutenticacionLDAP servicioAutenticacionLDAP,
                        Duration duracionSesion, Clock reloj) {
        this.usuarioDAO = usuarioDAO;
        this.servicioAutenticacionLDAP = servicioAutenticacionLDAP;
        this.duracionSesion = duracionSesion;
        this.reloj = reloj;
    }

    public Boolean autenticarUsuario(String usuario, String contrasenia) {
        String usuarioNormalizado = usuario.toUpperCase(Locale.ROOT);

        Boolean autenticado = servicioAutenticacionLDAP.autenticar(usuarioNormalizado, contrasenia);
        if (!Boolean.TRUE.equals(autenticado)) {
            return false;
        }

        Usuario usuarioEncontrado = usuarioDAO.buscarPorNombre(usuarioNormalizado);
        return usuarioEncontrado != null;
    }

    /**
     * CU001, paso 5. Devuelve un token opaco; el servidor guarda solo su hash y el vencimiento.
     */
    public String iniciarSesion(String usuario, String contrasenia) {
        if (!Boolean.TRUE.equals(autenticarUsuario(usuario, contrasenia))) {
            throw new ReglaNegocioException(MENSAJE_USUARIO_INVALIDO);
        }
        byte[] bytes = new byte[BYTES_TOKEN];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sesiones.put(hashear(token), reloj.instant().plus(duracionSesion));
        return token;
    }

    /**
     * Indica si el token corresponde a una sesión vigente. Quita las sesiones vencidas que encuentra.
     */
    public boolean validarSesion(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        String clave = hashear(token);
        Instant vencimiento = sesiones.get(clave);
        if (vencimiento == null) {
            return false;
        }
        if (!reloj.instant().isBefore(vencimiento)) {
            sesiones.remove(clave);
            return false;
        }
        return true;
    }

    private String hashear(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
