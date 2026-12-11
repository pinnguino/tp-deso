package com.utn.deso.tp.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemRespuestaDTO {
    private Long id;
    private Integer orden;
    private String descripcion;
    private Double ponderacion;

}
