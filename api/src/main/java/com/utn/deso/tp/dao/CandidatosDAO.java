package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;

import java.util.List;

public interface CandidatosDAO {

    void guardar(Candidato candidato);

    void actualizar(Candidato candidato);

    void eliminar(String nroCandidato);

    Candidato buscarPorId(String nroCandidato);

    List<Candidato> buscarCandidatos(String apellido, String nombre, String nroCandidato);

    /** CU001, paso 3.A.2: candidato vigente por tipo y número de documento, o null. */
    Candidato buscarPorDocumento(String tipoDocumento, String nroDocumento);
}
