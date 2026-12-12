package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoDTO {

    private String nroCandidato;
    private String apellido;
    private String nombre;
    private String tipoDocumento;
    private String nroDocumento;
    private LocalDate fechaNacimiento;
    private String genero;
    private String nacionalidad;
    private String email;
}
