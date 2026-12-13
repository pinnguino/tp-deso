package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.preguntas.Pregunta;

import java.util.List;

public interface PreguntasDAO {
    void guardar(Pregunta pregunta);
    void actualizar (Pregunta pregunta);
    void eliminar (Long id);
    Pregunta buscarPorId (Long id);
    Boolean existePregunta (String nombre, String enunciado, Long idFactor);
    Boolean existePregunta (String nombre, String enunciado, Long idFactor, Long idExcluir);
    List<Pregunta> buscarPorCriterio(String competencia, String factor, String nombre);
}