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

    private static final String MENSAJE_CANDIDATO_INVALIDO =
            "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato";

    private final UsuarioDAO usuarioDAO;
    private final ServicioAutenticacionLDAP servicioAutenticacionLDAP;
    private final CandidatosDAO candidatosDAO;
    private final CuestionarioDAO cuestionarioDAO;
    private final GestorCuestionarios gestorCuestionarios;
    private final Duration duracionSesion;
    private final Clock reloj;
    private final SecureRandom aleatorio = new SecureRandom();

    /** Clave: hash SHA-256 del token. Valor: datos de la sesión. Solo en memoria. */
    private final Map<String, Sesion> sesiones = new ConcurrentHashMap<>();

    @Autowired
    public GestorAutenticacion(UsuarioDAO usuarioDAO, ServicioAutenticacionLDAP servicioAutenticacionLDAP,
                               CandidatosDAO candidatosDAO, CuestionarioDAO cuestionarioDAO,
                               GestorCuestionarios gestorCuestionarios,
                               @Value("${app.sesion.duracion-horas:8}") long duracionHoras) {
        this(usuarioDAO, servicioAutenticacionLDAP, candidatosDAO, cuestionarioDAO, gestorCuestionarios,
                Duration.ofHours(duracionHoras), Clock.systemDefaultZone());
    }

    GestorAutenticacion(UsuarioDAO usuarioDAO, ServicioAutenticacionLDAP servicioAutenticacionLDAP,
                        CandidatosDAO candidatosDAO, CuestionarioDAO cuestionarioDAO,
                        GestorCuestionarios gestorCuestionarios, Duration duracionSesion, Clock reloj) {
        this.usuarioDAO = usuarioDAO;
        this.servicioAutenticacionLDAP = servicioAutenticacionLDAP;
        this.candidatosDAO = candidatosDAO;
        this.cuestionarioDAO = cuestionarioDAO;
        this.gestorCuestionarios = gestorCuestionarios;
        this.duracionSesion = duracionSesion;
        this.reloj = reloj;
    }

    /**
     * CU001, paso 3.A.2: el candidato entra con tipo y número de documento y la clave de su cuestionario
     * activo o en proceso. Cualquier falla devuelve el mismo mensaje (3.A.2.2).
     */
    public CuestionarioDTO autenticarCandidato(String tipoDocumento, String nroDocumento, String clave) {
        if (tipoDocumento == null || nroDocumento == null || clave == null) {
            throw new ReglaNegocioException(MENSAJE_CANDIDATO_INVALIDO);
        }
        Candidato candidato = candidatosDAO.buscarPorDocumento(tipoDocumento.trim(), nroDocumento.trim());
        if (candidato == null) {
            throw new ReglaNegocioException(MENSAJE_CANDIDATO_INVALIDO);
        }
        Cuestionario cuestionario = cuestionarioDAO.buscarActivoPorCandidato(candidato.getNroCandidato());
        if (cuestionario == null || !clave.trim().equals(cuestionario.getClaveIngreso())) {
            throw new ReglaNegocioException(MENSAJE_CANDIDATO_INVALIDO);
        }
        return gestorCuestionarios.obtenerCuestionarioActivo(candidato.getNroCandidato());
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
     * CU001, paso 5. Devuelve el token opaco y los datos del usuario; el servidor guarda solo el hash
     * del token y el vencimiento.
     */
    public SesionDTO iniciarSesion(String usuario, String contrasenia) {
        if (!Boolean.TRUE.equals(autenticarUsuario(usuario, contrasenia))) {
            throw new ReglaNegocioException(MENSAJE_USUARIO_INVALIDO);
        }
        String usuarioNormalizado = usuario.trim().toUpperCase(Locale.ROOT);
        Usuario usuarioEncontrado = usuarioDAO.buscarPorNombre(usuarioNormalizado);
        if (usuarioEncontrado == null) {
            throw new ReglaNegocioException(MENSAJE_USUARIO_INVALIDO);
        }

        byte[] bytes = new byte[BYTES_TOKEN];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sesiones.put(hashear(token), new Sesion(reloj.instant().plus(duracionSesion),
                usuarioEncontrado.getNombreUsuario(), usuarioEncontrado.getTipoUsuario()));
        return new SesionDTO(token, usuarioEncontrado.getNombreUsuario(), usuarioEncontrado.getTipoUsuario());
    }

    /**
     * Devuelve los datos de la sesión o {@code null} si el token no existe o venció.
     */
    public SesionDTO obtenerSesion(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        String clave = hashear(token);
        Sesion sesion = sesiones.get(clave);
        if (sesion == null) {
            return null;
        }
        if (!reloj.instant().isBefore(sesion.vencimiento())) {
            sesiones.remove(clave);
            return null;
        }
        return new SesionDTO(token, sesion.usuario(), sesion.tipoUsuario());
    }

    /**
     * Indica si el token corresponde a una sesión vigente.
     */
    public boolean validarSesion(String token) {
        return obtenerSesion(token) != null;
    }

    /**
     * Elimina la sesión asociada al token, si existe.
     */
    public void cerrarSesion(String token) {
        if (token != null && !token.isBlank()) {
            sesiones.remove(hashear(token));
        }
    }

    private String hashear(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    private record Sesion(Instant vencimiento, String usuario, String tipoUsuario) {
    }
}
