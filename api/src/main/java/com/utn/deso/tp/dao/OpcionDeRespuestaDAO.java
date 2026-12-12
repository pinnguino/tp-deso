package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.preguntas.OpcionDeRespuesta;

import java.util.List;

public interface OpcionDeRespuestaDAO {
    void guardar(OpcionDeRespuesta opcion);
    void actualizar (OpcionDeRespuesta opcion);
    void eliminar (Long id);
    OpcionDeRespuesta buscarPorId (Long id);
    List<OpcionDeRespuesta> buscarPorCriterio (String nombre);
    Boolean estaEnUso(Long id);

}

