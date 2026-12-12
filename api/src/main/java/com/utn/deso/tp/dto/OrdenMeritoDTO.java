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
public class OrdenMeritoDTO {

    private String nombrePuesto;

    private String empresa;

    private List<CandidatoMeritoDTO> candidatosAprobados = new ArrayList<>();

    private List<CandidatoMeritoDTO> candidatosNoAprobados = new ArrayList<>();

    private List<CandidatoMeritoDTO> otrosCandidatos = new ArrayList<>();
}
