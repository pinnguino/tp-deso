package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Pregunta tal como se muestra en un bloque del cuestionario.
 * Reemplaza a PreguntaDTO del diagrama hasta que Fati cree el DTO compartido.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PreguntaCuestionarioDTO {

    private Long id;

    private String nombre;

    private String enunciado;

    private String descripcion;

    private Long idFactor;

    private String nombreFactor;

    private String nombreCompetencia;

    private Long idOpcionRespuesta;

    private List<ItemRespuestaCuestionarioDTO> respuestas = new ArrayList<>();
}
