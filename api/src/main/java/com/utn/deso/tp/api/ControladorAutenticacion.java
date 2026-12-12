package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CuestionarioDTO;
import com.utn.deso.tp.dto.SesionDTO;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoints de CU001 (autenticar usuario). No pasan por el interceptor de sesión: son el punto de entrada.
 */
@RestController
@RequestMapping("/api/auth")
public class ControladorAutenticacion {

    private static final String PREFIJO = "Bearer ";

    private final GestorAutenticacion gestorAutenticacion;

    public ControladorAutenticacion(GestorAutenticacion gestorAutenticacion) {
        this.gestorAutenticacion = gestorAutenticacion;
    }

    /** CU001, pasos 1 a 3: devuelve el token y los datos de la sesión o 401 con el mensaje de la especificación. */
    @PostMapping("/login")
    public SesionDTO iniciarSesion(@RequestBody LoginRequest request) {
        return gestorAutenticacion.iniciarSesion(request.usuario(), request.contrasenia());
    }

    /** Consulta la sesión vigente a partir del token. */
    @GetMapping("/sesion")
    public SesionDTO sesion(@RequestHeader(value = "Authorization", required = false) String authorization) {
        SesionDTO sesion = gestorAutenticacion.obtenerSesion(token(authorization));
        if (sesion == null) {
            throw new ReglaNegocioException("La sesión no está activa");
        }
        return sesion;
    }

    /** Cierra la sesión asociada al token. */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cerrarSesion(@RequestHeader(value = "Authorization", required = false) String authorization) {
        gestorAutenticacion.cerrarSesion(token(authorization));
    }

    /** CU001, paso 3.A: el candidato se autentica con tipo y nro de documento y clave, y recibe su cuestionario. */
    @PostMapping("/candidato")
    public CuestionarioDTO autenticarCandidato(@RequestBody CandidatoRequest request) {
        return gestorAutenticacion.autenticarCandidato(request.tipoDocumento(), request.nroDocumento(), request.clave());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> credencialesInvalidas(ReglaNegocioException excepcion) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("mensaje", excepcion.getMessage()));
    }

    private String token(String authorization) {
        if (authorization == null || !authorization.startsWith(PREFIJO)) {
            return null;
        }
        return authorization.substring(PREFIJO.length()).trim();
    }

    public record LoginRequest(String usuario, String contrasenia) {
    }

    public record CandidatoRequest(String tipoDocumento, String nroDocumento, String clave) {
    }
}
