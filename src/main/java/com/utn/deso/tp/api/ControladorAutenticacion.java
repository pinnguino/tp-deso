package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CuestionarioDTO;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.servicios.GestorAutenticacion;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoints de CU001 (autenticar usuario). No pasan por el interceptor de sesión: son el punto de entrada.
 */
@RestController
@RequestMapping("/api/auth")
public class ControladorAutenticacion {

    private final GestorAutenticacion gestorAutenticacion;

    public ControladorAutenticacion(GestorAutenticacion gestorAutenticacion) {
        this.gestorAutenticacion = gestorAutenticacion;
    }

    /** CU001, pasos 1 a 3: devuelve el token de la sesión o 401 con el mensaje de la especificación. */
    @PostMapping("/login")
    public LoginResponse iniciarSesion(@RequestBody LoginRequest request) {
        String token = gestorAutenticacion.iniciarSesion(request.usuario(), request.contrasenia());
        return new LoginResponse(token);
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

    public record LoginRequest(String usuario, String contrasenia) {
    }

    public record LoginResponse(String token) {
    }

    public record CandidatoRequest(String tipoDocumento, String nroDocumento, String clave) {
    }
}
