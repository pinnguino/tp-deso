package com.utn.deso.tp.dao.impl;

import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioDAOImpl implements UsuarioDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Usuario buscarPorNombre(String nombreUsuario) {
        return em.createQuery(
                        "SELECT u FROM Usuario u WHERE u.nombreUsuario = :nombreUsuario",
                        Usuario.class)
                .setParameter("nombreUsuario", nombreUsuario)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
