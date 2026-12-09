package com.utn.deso.tp.dao.impl;

import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.entidad.competencias.Factor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class FactorDAOImpl implements FactorDAO {
    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void guardar(Factor factor){
        em.persist(factor);
    }

    @Override
    @Transactional
    public void actualizar (Factor factor){
        em.merge(factor);
    }

    @Override
    @Transactional

    public void eliminar(Long id){
        Factor factor= em.find(Factor.class, id);
        if (factor!=null){
            factor.setEliminado(true);
            em.merge(factor);
        }
    }

    @Override
    public Factor buscarPorId(Long id){
       return em.find(Factor.class, id);
    }

    @Override
    public List<Factor> buscarPorCriterio(String nombreCompetencia, String nombreFactor) {
        StringBuilder jpql = new StringBuilder(
                "SELECT DISTINCT f FROM Competencia c JOIN c.factores f WHERE f.eliminado = false"
        );

        if (nombreCompetencia != null && !nombreCompetencia.isBlank()) {
            jpql.append(" AND UPPER(c.nombre) LIKE UPPER(:nombreCompetencia)");
        }
        if (nombreFactor != null && !nombreFactor.isBlank()) {
            jpql.append(" AND UPPER(f.nombre) LIKE UPPER(:nombreFactor)");
        }

        TypedQuery<Factor> query = em.createQuery(jpql.toString(), Factor.class);

        if (nombreCompetencia != null && !nombreCompetencia.isBlank()) {
            query.setParameter("nombreCompetencia", "%" + nombreCompetencia.trim() + "%");
        }
        if (nombreFactor != null && !nombreFactor.isBlank()) {
            query.setParameter("nombreFactor", "%" + nombreFactor.trim() + "%");
        }

        return query.getResultList();
    }






}
