package com.utn.deso.tp.dao.impl;

import com.utn.deso.tp.dao.AuditoriaDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.RegistroAuditoria;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AuditoriaDAOImpl implements AuditoriaDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void guardar(RegistroAuditoria registro) {
        em.persist(registro);
    }
}
