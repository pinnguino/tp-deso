package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.TipoCompetencia;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * [STUB] Reemplazar por el DAO real de Fati.
 * Devuelve competencias de ejemplo hardcodeadas para poder probar el alta y la modificación de puestos.
 */
@Component
public class CompetenciaDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public Optional<Competencia> buscarPorId(Long id) {
        String codigo = "COMP-" + id;
        List<Competencia> existentes = entityManager
                .createQuery("select c from Competencia c where c.codigo = :codigo", Competencia.class)
                .setParameter("codigo", codigo)
                .getResultList();
        if (!existentes.isEmpty()) {
            return Optional.of(existentes.get(0));
        }
        Competencia competencia = new Competencia();
        competencia.setCodigo(codigo);
        competencia.setNombre("COMPETENCIA " + id);
        competencia.setDescripcion("Competencia de ejemplo");
        competencia.setTipo(TipoCompetencia.TECNICA);
        competencia.setEliminado(false);
        entityManager.persist(competencia);
        return Optional.of(competencia);
    }
}
