package com.utn.deso.tp.excepciones;

/**
 * Incumplimiento de una regla de negocio con un mensaje presentable al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
