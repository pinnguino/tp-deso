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
public class CuestionarioDTO {

    private Long idCuestionario;

    private String nombrePuesto;

    private String estado;

    private Integer cantidadPreguntas;

    private Integer bloqueActual;

    private Integer totalBloques;

    private List<PreguntaCuestionarioDTO> preguntas = new ArrayList<>();
}
