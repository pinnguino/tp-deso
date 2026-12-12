package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.competencias.Competencia;

import java.util.List;

public interface CompetenciaDAO {
    void guardar(Competencia competencia);
    void actualizar(Competencia competencia);
    void eliminar (Long id);
    Competencia buscarPorId(Long id);
    List<Competencia> buscarPorCriterio(String Nombre);
    Competencia buscarPorCodigo (String codigo);
    Boolean estaEnUso(Long id);
}
