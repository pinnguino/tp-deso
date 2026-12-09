package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

/**
 * [STUB] Reemplazar por el DAO real de Karen.
 * Devuelve un candidato de ejemplo hardcodeado para poder probar el flujo de evaluación.
 */
@Component
public class CandidatosDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public Optional<Candidato> buscarPorId(String nroCandidato) {
        Candidato candidato = entityManager.find(Candidato.class, nroCandidato);
        if (candidato == null) {
            candidato = new Candidato(nroCandidato, "PEREZ", "JUAN", "DNI", "30111222",
                    LocalDate.of(1985, 5, 12), "M", "ARGENTINA",
                    "juan.perez@example.com", "UNIVERSITARIO", Boolean.FALSE);
            entityManager.persist(candidato);
        }
        return Optional.of(candidato);
    }

    @Transactional
    public void guardar(Candidato candidato) {
        entityManager.persist(candidato);
    }
}
