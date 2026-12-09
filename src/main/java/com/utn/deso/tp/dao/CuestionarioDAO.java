package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.evaluarcandidatos.Cuestionario;
import com.utn.deso.tp.entidad.evaluarcandidatos.TipoEstado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CuestionarioDAO extends JpaRepository<Cuestionario, Long> {

    default Cuestionario guardar(Cuestionario cuestionario) {
        return save(cuestionario);
    }

    default void actualizar(Cuestionario cuestionario) {
        save(cuestionario);
    }

    default void eliminar(Long id) {
        deleteById(id);
    }

    default Optional<Cuestionario> buscarPorId(Long id) {
        return findById(id);
    }

    List<Cuestionario> findByCandidato_NroCandidatoAndEstadoInOrderByFechaCreacionDesc(
            String nroCandidato, Collection<TipoEstado> estados);

    default List<Cuestionario> buscarCuestionariosActivos(String nroCandidato) {
        return findByCandidato_NroCandidatoAndEstadoInOrderByFechaCreacionDesc(
                nroCandidato, List.of(TipoEstado.ACTIVO, TipoEstado.EN_PROCESO));
    }

    default Optional<Cuestionario> buscarActivoPorCandidato(String nroCandidato) {
        return buscarCuestionariosActivos(nroCandidato).stream().findFirst();
    }

    // CU032 paso 2: en proceso que superaron el tiempo máximo para completarse
    List<Cuestionario> findByEstadoAndFechaInicioBefore(TipoEstado estado, LocalDateTime limite);

    default List<Cuestionario> buscarEnProcesoVencidos(LocalDateTime limite) {
        return findByEstadoAndFechaInicioBefore(TipoEstado.EN_PROCESO, limite);
    }

    // CU032 paso 3: activos que superaron el tiempo máximo en ese estado
    List<Cuestionario> findByEstadoAndFechaCreacionBefore(TipoEstado estado, LocalDateTime limite);

    default List<Cuestionario> buscarActivosVencidos(LocalDateTime limite) {
        return findByEstadoAndFechaCreacionBefore(TipoEstado.ACTIVO, limite);
    }

    boolean existsByClaveIngreso(String claveIngreso);

    default boolean existeClaveIngreso(String claveIngreso) {
        return existsByClaveIngreso(claveIngreso);
    }

    List<Cuestionario> findByEvaluacion_Puesto_IdOrderByFechaCreacionDesc(Long idPuesto);

    default List<Cuestionario> buscarPorPuesto(Long idPuesto) {
        return findByEvaluacion_Puesto_IdOrderByFechaCreacionDesc(idPuesto);
    }

    List<Cuestionario> findByEvaluacion_Puesto_IdAndEstado(Long idPuesto, TipoEstado estado);

    // CU027 y CU028: un candidato fue evaluado cuando su cuestionario está COMPLETO
    default List<Cuestionario> buscarCompletosPorPuesto(Long idPuesto) {
        return findByEvaluacion_Puesto_IdAndEstado(idPuesto, TipoEstado.COMPLETO);
    }
}
