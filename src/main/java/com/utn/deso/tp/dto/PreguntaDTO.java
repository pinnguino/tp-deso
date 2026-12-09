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
public class PreguntaDTO {
    private Long id;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private Long idFactor;
    private Long idOpcionDeRespuesta;
    private String nombreCompetencia;
    private String nombreFactor;
    private List<ItemRespuestaDTO> respuestas = new ArrayList<>();
}