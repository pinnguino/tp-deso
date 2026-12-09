package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Candidato con la clave de ingreso generada para la evaluación.
 * Reemplaza a CandidatoClaveDTO del diagrama hasta que Karen cree el DTO compartido.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClaveCandidatoDTO {

    private String nroCandidato;

    private String apellido;

    private String nombre;

    private String tipoDocumento;

    private String nroDocumento;

    private String claveIngreso;
}
