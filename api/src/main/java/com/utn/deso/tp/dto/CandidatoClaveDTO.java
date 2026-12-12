package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Candidato con la clave de ingreso generada para la evaluación (CandidatoClaveDTO del diagrama de clases).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoClaveDTO {

    private String nroCandidato;

    private String apellido;

    private String nombre;

    private String tipoDocumento;

    private String nroDocumento;

    private String claveIngreso;
}
