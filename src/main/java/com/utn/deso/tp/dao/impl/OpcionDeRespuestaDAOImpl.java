package com.utn.deso.tp.dao.impl;

import com.utn.deso.tp.dao.OpcionDeRespuestaDAO;
import com.utn.deso.tp.entidad.preguntas.OpcionDeRespuesta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public class OpcionDeRespuestaDAOImpl implements OpcionDeRespuestaDAO {
    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void guardar(OpcionDeRespuesta opcion) {
        em.persist(opcion);
    }

    @Override
    @Transactional
    public void actualizar(OpcionDeRespuesta opcion) {
        em.merge(opcion);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        OpcionDeRespuesta opcion = em.find(OpcionDeRespuesta.class, id);
        if (opcion != null) {
            opcion.setEliminado(true);
            em.merge(opcion);
        }
    }

    @Override
    public OpcionDeRespuesta buscarPorId(Long id) {
        return em.find(OpcionDeRespuesta.class, id);
    }

    @Override
    public List<OpcionDeRespuesta> buscarPorCriterio(String nombre) {
        StringBuilder jpql = new StringBuilder(
                "SELECT o FROM OpcionDeRespuesta o WHERE o.eliminado = false"
        );

        if (nombre != null && !nombre.isBlank()) {
            jpql.append(" AND UPPER(o.nombre) LIKE UPPER(:nombre)");
        }

        TypedQuery<OpcionDeRespuesta> query = em.createQuery(jpql.toString(), OpcionDeRespuesta.class);

        if (nombre != null && !nombre.isBlank()) {
            query.setParameter("nombre", "%" + nombre.trim() + "%");
        }

        return query.getResultList();
    }

    @Override
    public Boolean estaEnUso(Long id) {
        if (id == null) {
            return false;
        }

        String jpql = "SELECT COUNT(p) FROM Pregunta p JOIN p.items i " +
                "WHERE p.eliminado = false AND i.opcionDeRespuesta.id = :id";

        Long cantidad = em.createQuery(jpql, Long.class)
                .setParameter("id", id)
                .getSingleResult();

        return cantidad > 0;
    }
}