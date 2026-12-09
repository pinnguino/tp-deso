package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Candidato habilitado o no para ser evaluado.
 * Reemplaza a CandidatoAEvaluarDTO del diagrama hasta que Karen cree el DTO compartido.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoEvaluacionDTO {

    private String nroCandidato;

    private String apellido;

    private String nombre;

    private String tipoDocumento;

    private String nroDocumento;

    private Boolean habilitado;
}
