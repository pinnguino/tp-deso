package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.puestos.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmpresaDAO extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findByRazonSocialIgnoreCase(String razonSocial);

    List<Empresa> findAllByOrderByRazonSocialAsc();
}
