package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.FactorDTO;
import com.utn.deso.tp.servicios.GestorFactores;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de CU016 (gestión de factores), CU017 (alta), CU018 (modificación) y CU019 (baja).
 */
@RestController
@RequestMapping("/api/factores")
public class ControladorFactores {

    private final GestorFactores gestorFactores;

    public ControladorFactores(GestorFactores gestorFactores) {
        this.gestorFactores = gestorFactores;
    }

    /** CU016, pasos 2 a 4. */
    @GetMapping
    public List<FactorDTO> buscar(@RequestParam(required = false) String competencia,
                                  @RequestParam(required = false) String nombre) {
        return gestorFactores.buscarFactores(competencia, nombre);
    }

    /** CU017, pasos 2 y 3. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void darAlta(@RequestBody FactorDTO dto) {
        gestorFactores.darAltaFactor(dto);
    }

    /** CU018, pasos 2 y 3. */
    @PutMapping
    public void modificar(@RequestBody FactorDTO dto) {
        gestorFactores.modificarFactor(dto);
    }

    /** CU019, pasos 2 y 3. El usuario se toma de la sesión para la auditoría (requerimiento especial). */
    @DeleteMapping("/{id}")
    public void darBaja(@PathVariable Long id, @RequestAttribute("usuario") String usuario) {
        gestorFactores.darBajaFactor(id, usuario);
    }
}
