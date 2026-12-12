package com.utn.deso.tp.dao.impl;

import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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
                .getResultList()
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional
    public void guardar(Usuario usuario) {
        em.persist(usuario);
    }
}
