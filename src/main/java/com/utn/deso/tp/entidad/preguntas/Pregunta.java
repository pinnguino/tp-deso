package com.utn.deso.tp.entidad.preguntas;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Pregunta {
    private Integer id;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private Boolean eliminado;
    private List<ItemsRespuesta> items = new ArrayList<>();

    public Pregunta(Integer id, String nombre, String enunciado, String descripcion, Boolean eliminado, List<ItemsRespuesta> items) {
        this.id = id;
        this.nombre = nombre;
        this.enunciado = enunciado;
        this.descripcion = descripcion;
        this.eliminado = eliminado;
        this.items = items;
    }

    public void agregarItemRespuesta(ItemsRespuesta item) {
        this.items.add(item);
    }

}