package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;

public interface UsuarioDAO {

    Usuario buscarPorNombre(String nombreUsuario);

    void guardar(Usuario usuario);
}
