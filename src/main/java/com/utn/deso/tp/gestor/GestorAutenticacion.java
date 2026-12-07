package com.utn.deso.tp.gestor;

import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import com.utn.deso.tp.servicios.ServicioAutenticacionLDAP;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class GestorAutenticacion {

    private final UsuarioDAO usuarioDAO;
    private final ServicioAutenticacionLDAP servicioAutenticacionLDAP;

    public GestorAutenticacion(UsuarioDAO usuarioDAO, ServicioAutenticacionLDAP servicioAutenticacionLDAP) {
        this.usuarioDAO = usuarioDAO;
        this.servicioAutenticacionLDAP = servicioAutenticacionLDAP;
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
}
