package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.competencias.Factor;

import java.util.List;

public interface FactorDAO {
    void guardar(Factor factor);
    void actualizar (Factor factor);
    void eliminar (Long id);
    Factor buscarPorId(Long id);
    List<Factor> buscarPorCriterio (String nombreCompetencia, String nombreFactor);
}
