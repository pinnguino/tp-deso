package com.utn.deso.tp.excepciones;

import java.util.List;

/**
 * Agrupa todas las omisiones detectadas en una validación (CU009 paso 2.A, CU010 paso 2.A, CU026 paso 6.A).
 */
public class ValidacionException extends RuntimeException {

    private final List<String> errores;

    public ValidacionException(List<String> errores) {
        super(String.join("; ", errores));
        this.errores = List.copyOf(errores);
    }

    public List<String> getErrores() {
        return errores;
    }
}
