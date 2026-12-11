package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.FactorDTO;
import com.utn.deso.tp.servicios.GestorFactores;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de CU017 (alta de factor), necesario para poder cargar preguntas.
 */
@RestController
@RequestMapping("/api/factores")
public class ControladorFactores {

    private final GestorFactores gestorFactores;

    public ControladorFactores(GestorFactores gestorFactores) {
        this.gestorFactores = gestorFactores;
    }

    /** CU017, pasos 2 y 3. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void darAlta(@RequestBody FactorDTO dto) {
        gestorFactores.darAltaFactor(dto);
    }
}
