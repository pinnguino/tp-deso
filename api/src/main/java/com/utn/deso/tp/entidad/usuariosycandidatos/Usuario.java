package com.utn.deso.tp.entidad.usuariosycandidatos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 15)
    private String nombreUsuario;

    @Column(name = "tipo_usuario", nullable = false)
    private String tipoUsuario;

    /** Hash BCrypt de la contraseña (CU001, decisión 9.1). Nunca se guarda en texto plano. */
    @Column(name = "contrasenia_hash", nullable = false)
    private String contraseniaHash;
}
