package com.utn.deso.tp.entidad.preguntas;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "opcion_respuesta")
@Getter
@Setter
@NoArgsConstructor
public class OpcionDeRespuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String descripcion;

    private Boolean eliminado = false;

    /** Lista de opciones (orden y descripción), CU029 y CU030. */
    @OneToMany(mappedBy = "opcionDeRespuesta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    private List<ItemOpcionDeRespuesta> items = new ArrayList<>();

    public OpcionDeRespuesta(Long id, String nombre, String descripcion, Boolean eliminado) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.eliminado = eliminado;
    }

    public void agregarItem(ItemOpcionDeRespuesta item) {
        this.items.add(item);
        item.setOpcionDeRespuesta(this);
    }
}
