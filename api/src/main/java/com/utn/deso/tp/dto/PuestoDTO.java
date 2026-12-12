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
public class PuestoDTO {

    private Long id;

    private String codigo;

    private String nombrePuesto;

    private String descripcion;

    private String empresa;

    private List<PuestoCompetenciaDTO> competencias = new ArrayList<>();
}
