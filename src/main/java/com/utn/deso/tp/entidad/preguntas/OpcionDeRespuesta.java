package com.utn.deso.tp.entidad.preguntas;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@NoArgsConstructor

public class OpcionDeRespuesta {
    private Integer id;
    private String nombre;
    private String descripcion;
    private Boolean eliminado;

    public OpcionDeRespuesta(Integer id, String nombre, String descripcion, Boolean eliminado) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.eliminado = eliminado;
    }
}
