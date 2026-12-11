package com.utn.deso.tp.entidad.preguntas;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor

public class OpcionDeRespuesta {
    private Integer id;
    private String nombre;
    private String descripcion;
    private Boolean eliminado;
}
