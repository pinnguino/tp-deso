package com.utn.deso.tp.entidad.usuariosycandidatos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "candidato")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "nroCandidato")
@ToString
public class Candidato {

    @Id
    @Column(name = "nro_candidato", nullable = false, unique = true)
    private String nroCandidato;

    @Column(name = "apellido")
    private String apellido;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "tipo_documento", length = 3)
    private String tipoDocumento;

    @Column(name = "nro_documento")
    private String nroDocumento;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "genero", length = 1)
    private String genero;

    @Column(name = "nacionalidad")
    private String nacionalidad;

    @Column(name = "email")
    private String email;

    @Column(name = "escolaridad")
    private String escolaridad;

    @Column(name = "eliminado", nullable = false)
    private Boolean eliminado = Boolean.FALSE;
}
