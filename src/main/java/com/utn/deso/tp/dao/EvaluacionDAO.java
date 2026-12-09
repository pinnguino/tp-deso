package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.evaluarcandidatos.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EvaluacionDAO extends JpaRepository<Evaluacion, Long> {

    default Evaluacion guardar(Evaluacion evaluacion) {
        return save(evaluacion);
    }

    default void actualizar(Evaluacion evaluacion) {
        save(evaluacion);
    }

    default void eliminar(Long id) {
        deleteById(id);
    }

    default Optional<Evaluacion> buscarPorId(Long id) {
        return findById(id);
    }

    @Query("select e from Evaluacion e where e.puesto.id = :idPuesto order by e.fechaCreacion desc")
    List<Evaluacion> buscarPorPuesto(@Param("idPuesto") Long idPuesto);
}
