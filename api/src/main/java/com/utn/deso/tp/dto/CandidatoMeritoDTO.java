package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoMeritoDTO {

    private String tipoDocumento;

    private String nroDocumento;

    private String apellido;

    private String nombre;

    private Double puntajeObtenido;

    private String estadoCuestionario;

    private LocalDateTime fechaInicio;

    private LocalDateTime fechaFin;

    private LocalDateTime fechaUltimoIngreso;

    private Integer cantidadAccesos;
}
