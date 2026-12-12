package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PuestoCompetenciaDTO {

    private Long idCompetencia;

    private String nombreCompetencia;

    private Double ponderacionRequerida;
}
