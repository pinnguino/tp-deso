package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.AuditoriaDAO;
import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.RegistroAuditoria;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class GestorAuditoria {

    private final AuditoriaDAO auditoriaDAO;
    private final UsuarioDAO usuarioDAO;

    public GestorAuditoria(AuditoriaDAO auditoriaDAO, UsuarioDAO usuarioDAO) {
        this.auditoriaDAO = auditoriaDAO;
        this.usuarioDAO = usuarioDAO;
    }

    public void registrarOperacion(String usuario, String operacion, String entidad) {
        // CU001, requerimientos especiales: el identificador de usuario es siempre en mayúsculas
        Usuario usuarioEncontrado = usuario == null
                ? null : usuarioDAO.buscarPorNombre(usuario.trim().toUpperCase(java.util.Locale.ROOT));
        if (usuarioEncontrado == null) {
            throw new ReglaNegocioException(
                    "No se puede registrar la operación porque el usuario no existe: " + usuario);
        }

        RegistroAuditoria registro = new RegistroAuditoria();
        registro.setFechaHora(LocalDateTime.now());
        registro.setOperacionRealizada(operacion);
        registro.setEntidadAfectada(entidad);
        registro.setIdUsuario(usuarioEncontrado.getId());

        auditoriaDAO.guardar(registro);
    }
}
