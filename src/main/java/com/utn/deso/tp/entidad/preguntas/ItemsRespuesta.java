package com.utn.deso.tp.entidad.preguntas;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor


public class ItemsRespuesta {
    private Long id;
    private Integer orden;
    private String descripcion;
    private Double ponderacion;
    private OpcionDeRespuesta opcionDeRespuesta;
}
