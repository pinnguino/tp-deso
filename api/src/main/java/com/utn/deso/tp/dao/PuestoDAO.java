package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.puestos.Empresa;
import com.utn.deso.tp.entidad.puestos.Puesto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PuestoDAO extends JpaRepository<Puesto, Long> {

    default void guardar(Puesto puesto) {
        save(puesto);
    }

    default void actualizar(Puesto puesto) {
        save(puesto);
    }

    // CU011 paso 3: la baja del puesto es lógica
    default void eliminar(Long id) {
        findById(id).ifPresent(puesto -> {
            puesto.setEliminado(true);
            save(puesto);
        });
    }

    /** Devuelve el puesto vigente o {@code null} si no existe o fue dado de baja (diagrama de clases). */
    default Puesto buscarPorId(Long id) {
        return findById(id).filter(puesto -> !Boolean.TRUE.equals(puesto.getEliminado())).orElse(null);
    }

    @Query("select p from Puesto p where p.eliminado = false order by p.nombrePuesto")
    List<Puesto> listarTodos();

    // CU008, requerimiento especial: el criterio de búsqueda es "contiene"
    @Query("""
            select p from Puesto p join p.empresa e
            where p.eliminado = false
              and (:codigo = '' or upper(p.codigo) like upper(concat('%', :codigo, '%')))
              and (:nombre = '' or upper(p.nombrePuesto) like upper(concat('%', :nombre, '%')))
              and (:empresa = '' or upper(e.razonSocial) like upper(concat('%', :empresa, '%')))
            order by p.nombrePuesto
            """)
    List<Puesto> buscarPorCriterio(@Param("codigo") String codigo,
                                   @Param("nombre") String nombre,
                                   @Param("empresa") String empresa);

    Optional<Puesto> findByNombrePuestoIgnoreCaseAndEliminadoFalse(String nombrePuesto);

    default Optional<Puesto> buscarPorNombre(String nombrePuesto) {
        return findByNombrePuestoIgnoreCaseAndEliminadoFalse(nombrePuesto);
    }

    boolean existsByCodigoIgnoreCaseAndEliminadoFalse(String codigo);

    default boolean existePorCodigo(String codigo) {
        return existsByCodigoIgnoreCaseAndEliminadoFalse(codigo);
    }

    @Query("select e from Empresa e where upper(e.razonSocial) = upper(:razonSocial)")
    Optional<Empresa> buscarEmpresaPorRazonSocial(@Param("razonSocial") String razonSocial);

    // CU011 paso 2: el puesto no puede eliminarse si tiene evaluaciones asociadas
    @Query("select count(ev) from Evaluacion ev where ev.puesto.id = :idPuesto")
    long contarEvaluaciones(@Param("idPuesto") Long idPuesto);

    default boolean existeEvaluacionParaPuesto(Long idPuesto) {
        return contarEvaluaciones(idPuesto) > 0;
    }

    // CU010 paso 2.C: no se pueden agregar/quitar competencias si ya hay cuestionarios generados
    @Query("select count(c) from Cuestionario c where c.evaluacion.puesto.id = :idPuesto")
    long contarCuestionarios(@Param("idPuesto") Long idPuesto);

    default boolean existeCuestionarioParaPuesto(Long idPuesto) {
        return contarCuestionarios(idPuesto) > 0;
    }
}
