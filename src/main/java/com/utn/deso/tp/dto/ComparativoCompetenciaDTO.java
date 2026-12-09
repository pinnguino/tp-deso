package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ComparativoCompetenciaDTO {

    private String nombreCompetencia;

    private Double ponderacionRequerida;

    private Double puntajeObtenido;
}
