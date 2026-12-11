package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Candidato habilitado o no para ser evaluado (CandidatoAEvaluarDTO del diagrama de clases).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoAEvaluarDTO {

    private String nroCandidato;

    private String apellido;

    private String nombre;

    private String tipoDocumento;

    private String nroDocumento;

    private Boolean habilitado;
}
