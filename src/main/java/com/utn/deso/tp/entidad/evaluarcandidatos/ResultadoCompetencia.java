package com.utn.deso.tp.entidad.evaluarcandidatos;

import com.utn.deso.tp.entidad.competencias.Competencia;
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

import java.time.LocalDateTime;

@Entity
@Table(name = "resultado_competencia")
@Getter
@Setter
@NoArgsConstructor
public class ResultadoCompetencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double puntajeObtenido;

    private LocalDateTime fechaCalculo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cuestionario_id")
    private Cuestionario cuestionario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "competencia_id")
    private Competencia competencia;
}
