package com.utn.deso.tp.dao.impl;

import com.utn.deso.tp.dao.CandidatosDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Repository
public class CandidatosDAOImpl implements CandidatosDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void guardar(Candidato candidato) {
        em.persist(candidato);
    }

    @Override
    @Transactional
    public void actualizar(Candidato candidato) {
        em.merge(candidato);
    }

    @Override
    @Transactional
    public void eliminar(String nroCandidato) {
        Candidato candidato = em.find(Candidato.class, nroCandidato);
        if (candidato != null) {
            candidato.setEliminado(true);
        }
    }

    @Override
    public Candidato buscarPorId(String nroCandidato) {
        return em.find(Candidato.class, nroCandidato);
    }

    @Override
    public List<Candidato> buscarCandidatos(String apellido, String nombre, String nroCandidato) {
        StringBuilder jpql = new StringBuilder("SELECT c FROM Candidato c");
        List<String> condiciones = new ArrayList<>();

        // CU006/CU025: los candidatos con baja lógica no se listan ni se pueden evaluar
        condiciones.add("c.eliminado = false");

        if (apellido != null && !apellido.isBlank()) {
            condiciones.add("LOWER(c.apellido) LIKE :apellido");
        }
        if (nombre != null && !nombre.isBlank()) {
            condiciones.add("LOWER(c.nombre) LIKE :nombre");
        }
        if (nroCandidato != null && !nroCandidato.isBlank()) {
            condiciones.add("c.nroCandidato = :nroCandidato");
        }

        if (!condiciones.isEmpty()) {
            jpql.append(" WHERE ").append(String.join(" AND ", condiciones));
        }

        TypedQuery<Candidato> query = em.createQuery(jpql.toString(), Candidato.class);

        if (apellido != null && !apellido.isBlank()) {
            query.setParameter("apellido", "%" + apellido.toLowerCase() + "%");
        }
        if (nombre != null && !nombre.isBlank()) {
            query.setParameter("nombre", "%" + nombre.toLowerCase() + "%");
        }
        if (nroCandidato != null && !nroCandidato.isBlank()) {
            query.setParameter("nroCandidato", nroCandidato);
        }

        return query.getResultList();
    }

    @Override
    public Candidato buscarPorDocumento(String tipoDocumento, String nroDocumento) {
        return em.createQuery(
                        "SELECT c FROM Candidato c WHERE c.tipoDocumento = :tipo AND c.nroDocumento = :nro "
                                + "AND c.eliminado = false",
                        Candidato.class)
                .setParameter("tipo", tipoDocumento)
                .setParameter("nro", nroDocumento)
                .getResultList()
                .stream()
                .findFirst()
                .orElse(null);
    }
}
