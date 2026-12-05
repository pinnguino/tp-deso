package com.utn.deso.tp.entidad.preguntas;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@NoArgsConstructor


public class ItemsRespuesta {
    private Integer id;
    private Integer orden;
    private String descripcion;
    private Double ponderacion;
    private OpcionDeRespuesta opcionDeRespuesta;

    public ItemsRespuesta(Integer id, Integer orden, String descripcion, Double ponderacion, OpcionDeRespuesta opcionDeRespuesta) {
        this.id = id;
        this.orden = orden;
        this.ponderacion = ponderacion;
        this.opcionDeRespuesta = opcionDeRespuesta;
    }
}
