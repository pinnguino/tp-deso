package com.utn.deso.tp.entidad.competencias;

import com.utn.deso.tp.entidad.preguntas.Pregunta;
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
@Table(name = "factor")
@Getter
@Setter
@NoArgsConstructor
public class Factor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;

    private String nombre;

    private String descripcion;

    private Integer nroOrden;

    private Boolean eliminado = false;

    @ManyToOne(optional = false)
    @JoinColumn(name = "competencia_id")
    private Competencia competencia;

    @OneToMany(mappedBy = "factor")
    private List<Pregunta> preguntas = new ArrayList<>();
}
