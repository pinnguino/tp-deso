package com.utn.deso.tp.api;

import com.utn.deso.tp.servicios.GestorAutenticacion;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Portero de CU001: antes de cada request mira en memoria si la sesión está activa. La sesión se identifica con
 * el token que devolvió el login y se valida con {@link GestorAutenticacion#validarSesion(String)}.
 */
@Component
public class SesionInterceptor implements HandlerInterceptor {

    private static final String PREFIJO = "Bearer ";

    private final GestorAutenticacion gestorAutenticacion;

    public SesionInterceptor(GestorAutenticacion gestorAutenticacion) {
        this.gestorAutenticacion = gestorAutenticacion;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String cabecera = request.getHeader("Authorization");
        if (cabecera == null || !cabecera.startsWith(PREFIJO)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Sesión no iniciada");
            return false;
        }
        if (!gestorAutenticacion.validarSesion(cabecera.substring(PREFIJO.length()).trim())) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "La sesión no está activa");
            return false;
        }
        return true;
    }
}
