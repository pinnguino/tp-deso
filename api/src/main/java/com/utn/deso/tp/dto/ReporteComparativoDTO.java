package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReporteComparativoDTO {

    private String nombrePuesto;

    private String nombreCandidato;

    private List<ComparativoCompetenciaDTO> competencias = new ArrayList<>();
}
