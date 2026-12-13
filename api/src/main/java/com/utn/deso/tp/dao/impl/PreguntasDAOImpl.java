package com.utn.deso.tp.dao.impl;

import com.utn.deso.tp.dao.PreguntasDAO;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository

public class PreguntasDAOImpl  implements PreguntasDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void guardar(Pregunta pregunta) {
        em.persist(pregunta);
    }

    @Override
    @Transactional
    public void actualizar(Pregunta pregunta) {
        em.merge(pregunta);
    }

    @Override
    @Transactional

    public void eliminar(Long id) {
        Pregunta pregunta=em.find(Pregunta.class, id);
        if (pregunta!=null){
            pregunta.setEliminado(true);
            em.merge(pregunta);
        }
    }


    @Override
    public Pregunta buscarPorId(Long id) {
        return em.find(Pregunta.class, id);
    }

    @Override
    public Boolean existePregunta(String nombre, String enunciado, Long idFactor) {
        return existePregunta(nombre, enunciado, idFactor, null);
    }

    @Override
    public Boolean existePregunta(String nombre, String enunciado, Long idFactor, Long idExcluir) {
        String jpql = "SELECT COUNT(p) FROM Factor f JOIN f.preguntas p " +
                "WHERE f.id = :idFactor AND p.eliminado = false " +
                "AND (UPPER(p.nombre) = UPPER(:nombre) OR UPPER(p.enunciado) = UPPER(:enunciado))";
        if (idExcluir != null) {
            jpql += " AND p.id <> :idExcluir";
        }
        TypedQuery<Long> query = em.createQuery(jpql, Long.class)
                .setParameter("idFactor", idFactor)
                .setParameter("nombre", nombre)
                .setParameter("enunciado", enunciado);
        if (idExcluir != null) {
            query.setParameter("idExcluir", idExcluir);
        }
        Long cantidad = query.getSingleResult();
        return cantidad > 0;
    }

    @Override
    public List<Pregunta> buscarPorCriterio(String competencia, String factor, String nombre) {
        StringBuilder jpql= new StringBuilder("SELECT DISTINCT p FROM Competencia c JOIN c.factores f JOIN f.preguntas p WHERE p.eliminado = false"
        );
        if (competencia!=null && !competencia.isBlank()){
            jpql.append(" AND UPPER(c.nombre) LIKE UPPER (:competencia)");
        }
        if (factor!=null && !factor.isBlank()){
            jpql.append(" AND UPPER(f.nombre) LIKE UPPER(:factor)");
        }

        if (nombre!=null && !nombre.isBlank()){
            jpql.append(" AND UPPER(p.nombre) LIKE UPPER(:nombre)");
        }

        TypedQuery<Pregunta> query= em.createQuery(jpql.toString(), Pregunta.class);

        if (competencia != null && !competencia.isBlank()) {
            query.setParameter("competencia", "%" + competencia.trim() + "%");
        }
        if (factor != null && !factor.isBlank()) {
            query.setParameter("factor", "%" + factor.trim() + "%");
        }
        if (nombre != null && !nombre.isBlank()) {
            query.setParameter("nombre", "%" + nombre.trim() + "%");
        }

        return query.getResultList();

    }
}
