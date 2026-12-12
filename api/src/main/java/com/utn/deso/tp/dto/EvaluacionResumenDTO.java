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
public class EvaluacionResumenDTO {

    private Long id;

    private LocalDateTime fechaCreacion;

    private String nombreArchivoExcel;

    private Integer cantidadCandidatos;

    private Integer cantidadCompletos;
}
