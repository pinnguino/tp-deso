package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.EmpresaDTO;
import com.utn.deso.tp.servicios.GestorEmpresas;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Soporte para CU009: empresas disponibles para el alta de puestos.
 */
@RestController
@RequestMapping("/api/empresas")
public class ControladorEmpresas {

    private final GestorEmpresas gestorEmpresas;

    public ControladorEmpresas(GestorEmpresas gestorEmpresas) {
        this.gestorEmpresas = gestorEmpresas;
    }

    @GetMapping
    public List<EmpresaDTO> listar() {
        return gestorEmpresas.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void darAlta(@RequestBody EmpresaDTO dto) {
        gestorEmpresas.darAlta(dto);
    }
}
