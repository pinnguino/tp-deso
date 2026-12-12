package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Implementación de ServicioAutenticacionLDAP que valida contra la base de datos (CU001, paso 5).
 * Es una simulación del LDAP de la organización: la interfaz del diagrama no cambia y, si luego se
 * conecta un LDAP real, basta con otra implementación de la misma interfaz.
 */
@Service
public class ServicioAutenticacionBD implements ServicioAutenticacionLDAP {

    /** CU001, requerimientos especiales: longitud máxima del identificador y de la contraseña. */
    static final int LONGITUD_MAXIMA_USUARIO = 15;
    static final int LONGITUD_MAXIMA_CONTRASENIA = 20;

    private final UsuarioDAO usuarioDAO;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public ServicioAutenticacionBD(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    public Boolean autenticar(String usuario, String contrasenia) {
        if (usuario == null || contrasenia == null) {
            return false;
        }
        String nombre = usuario.trim().toUpperCase(Locale.ROOT);
        if (nombre.isEmpty() || nombre.length() > LONGITUD_MAXIMA_USUARIO
                || contrasenia.length() > LONGITUD_MAXIMA_CONTRASENIA) {
            return false;
        }
        Usuario encontrado = usuarioDAO.buscarPorNombre(nombre);
        return encontrado != null && encoder.matches(contrasenia, encontrado.getContraseniaHash());
    }
}
