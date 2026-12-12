package com.utn.deso.tp.entidad.preguntas;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Item de la plantilla de una opción de respuesta (orden de visualización y descripción).
 * No es de una pregunta: cada pregunta copia estos datos en sus ItemsRespuesta (CU029, CU021).
 * Entidad añadida al diagrama por la decisión A1 (ACLARAR 14); el diagrama debe actualizarse.
 */
@Entity
@Table(name = "item_opcion_respuesta")
@Getter
@Setter
@NoArgsConstructor
public class ItemOpcionDeRespuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer orden;

    private String descripcion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "opcion_respuesta_id")
    private OpcionDeRespuesta opcionDeRespuesta;

    public ItemOpcionDeRespuesta(Integer orden, String descripcion) {
        this.orden = orden;
        this.descripcion = descripcion;
    }
}
