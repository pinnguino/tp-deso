package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Opción de respuesta presentada al candidato.
 * Reemplaza a ItemRespuestaDTO del diagrama hasta que Fati cree el DTO compartido.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemRespuestaCuestionarioDTO {

    private Long id;

    private Integer orden;

    private String descripcion;

    private Double ponderacion;
}
