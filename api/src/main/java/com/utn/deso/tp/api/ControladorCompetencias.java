package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CompetenciaDTO;
import com.utn.deso.tp.servicios.GestorCompetencias;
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
 * Endpoints de CU012 (gestión), CU013 (alta), CU014 (modificación) y CU015 (baja).
 */
@RestController
@RequestMapping("/api/competencias")
public class ControladorCompetencias {

    private final GestorCompetencias gestorCompetencias;

    public ControladorCompetencias(GestorCompetencias gestorCompetencias) {
        this.gestorCompetencias = gestorCompetencias;
    }

    /** CU012: listado por nombre (criterio "contiene"). */
    @GetMapping
    public List<CompetenciaDTO> gestionar(@RequestParam(required = false) String nombre) {
        return gestorCompetencias.gestionarCompetencias(nombre);
    }

    /** CU013, pasos 2 y 3. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void darAlta(@RequestBody CompetenciaDTO dto) {
        gestorCompetencias.darAltaCompetencia(dto);
    }

    /** CU014, pasos 2 y 3. */
    @PutMapping
    public void modificar(@RequestBody CompetenciaDTO dto) {
        gestorCompetencias.modificarCompetencia(dto);
    }

    /** CU015, pasos 2 y 3. El usuario se toma de la sesión para la auditoría (requerimiento especial). */
    @DeleteMapping("/{id}")
    public void darBaja(@PathVariable Long id, @RequestAttribute("usuario") String usuario) {
        gestorCompetencias.darBajaCompetencia(id, usuario);
    }
}
