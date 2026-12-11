package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;

import java.util.List;

public interface CandidatosDAO {

    void guardar(Candidato candidato);

    void actualizar(Candidato candidato);

    void eliminar(String nroCandidato);

    Candidato buscarPorId(String nroCandidato);

    List<Candidato> buscarCandidatos(String apellido, String nombre, String nroCandidato);
}
