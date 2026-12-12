package com.utn.deso.tp.api;

import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

/**
 * Traduce las excepciones de negocio a respuestas HTTP. Los mensajes son los de las especificaciones.
 */
@RestControllerAdvice
public class ManejadorDeErrores {

    /** CU021 y CU022, paso 2.A (y equivalentes): se informan todas las omisiones. */
    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<Map<String, List<String>>> validacion(ValidacionException excepcion) {
        return ResponseEntity.badRequest().body(Map.of("errores", excepcion.getErrores()));
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> reglaNegocio(ReglaNegocioException excepcion) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", excepcion.getMessage()));
    }
}
