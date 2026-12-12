package com.utn.deso.tp.entidad.preguntas;

import com.utn.deso.tp.entidad.competencias.Factor;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pregunta")
@Getter
@Setter
@NoArgsConstructor
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String enunciado;

    private String descripcion;

    private Boolean eliminado = false;

    @ManyToOne(optional = false)
    @JoinColumn(name = "factor_id")
    private Factor factor;

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemsRespuesta> items = new ArrayList<>();

    public Pregunta(Long id, String nombre, String enunciado, String descripcion, Boolean eliminado, List<ItemsRespuesta> items) {
        this.id = id;
        this.nombre = nombre;
        this.enunciado = enunciado;
        this.descripcion = descripcion;
        this.eliminado = eliminado;
        this.items = items;
    }

    public void agregarItemRespuesta(ItemsRespuesta item) {
        this.items.add(item);
        item.setPregunta(this);
    }
}
