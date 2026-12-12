package com.utn.deso.tp.dao.impl;

import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class CompetenciaDAOImpl  implements CompetenciaDAO {
 @PersistenceContext
 private EntityManager em;
 @Override
    @Transactional
    public void guardar (Competencia competencia){
     em.persist(competencia);
 }
 @Override
    @Transactional
    public void actualizar (Competencia competencia ){
     em.merge(competencia);
 }

 @Override
    @Transactional
    public void eliminar (Long id){
     Competencia competencia=em.find(Competencia.class, id);
     if (competencia!=null){
         competencia.setEliminado(true);
         em.merge(competencia);
     }
 }

 @Override
    public Competencia buscarPorId(Long id){
     Competencia competencia=em.find(Competencia.class, id);
     return competencia;
 }
 @Override
    public List<Competencia> buscarPorCriterio(String nombre){
     StringBuilder jpql = new StringBuilder(
             "SELECT c FROM Competencia c WHERE c.eliminado = false"
     );

     if (nombre != null && !nombre.isBlank()) {
         jpql.append(" AND UPPER(c.nombre) LIKE UPPER(:nombre)");
     }

     TypedQuery<Competencia> query = em.createQuery(jpql.toString(), Competencia.class);

     if (nombre != null && !nombre.isBlank()) {
         query.setParameter("nombre", "%" + nombre.trim() + "%");
     }

     return query.getResultList();
 }
 @Override
 public Competencia buscarPorCodigo (String codigo){
     if (codigo==null || codigo.isBlank()){
         return null;
     }
     String jpql= "SELECT c FROM Competencia c WHERE c.eliminado=false AND UPPER(c.codigo)=UPPER(:codigo)";
     return em.createQuery(jpql, Competencia.class)
             .setParameter("codigo", codigo.trim())
             .getResultStream()
             .findFirst()
             .orElse(null);
 }

 @Override
    public Boolean estaEnUso(Long id){
     if(id==null){
         return false;
     }
     String jpqlFactores = "SELECT COUNT(f) FROM Competencia c JOIN c.factores f " +
             "WHERE c.id = :id AND f.eliminado = false";
     Long cantFactores = em.createQuery(jpqlFactores, Long.class)
             .setParameter("id", id)
             .getSingleResult();

     if (cantFactores > 0) {
         return true;
     }

     String jpqlPuestos = "SELECT COUNT(pc) FROM PuestoCompetencia pc " +
             "WHERE pc.competencia.id = :id";
     Long cantPuestos = em.createQuery(jpqlPuestos, Long.class)
             .setParameter("id", id)
             .getSingleResult();

     return cantPuestos > 0;
 }

}
