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

@Entity
@Table(name = "item_respuesta")
@Getter
@Setter
@NoArgsConstructor
public class ItemsRespuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer orden;

    private String descripcion;

    private Double ponderacion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pregunta_id")
    private Pregunta pregunta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "opcion_respuesta_id")
    private OpcionDeRespuesta opcionDeRespuesta;

    public ItemsRespuesta(Long id, Integer orden, String descripcion, Double ponderacion, OpcionDeRespuesta opcionDeRespuesta) {
        this.id = id;
        this.orden = orden;
        this.descripcion = descripcion;
        this.ponderacion = ponderacion;
        this.opcionDeRespuesta = opcionDeRespuesta;
    }
}
