package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CompetenciaDTO;
import com.utn.deso.tp.servicios.GestorCompetencias;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de CU013 (alta de competencia) y CU012 (gestión), necesarios para poder cargar factores y preguntas.
 */
@RestController
@RequestMapping("/api/competencias")
public class ControladorCompetencias {

    private final GestorCompetencias gestorCompetencias;

    public ControladorCompetencias(GestorCompetencias gestorCompetencias) {
        this.gestorCompetencias = gestorCompetencias;
    }

    /** CU013, pasos 2 y 3. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void darAlta(@RequestBody CompetenciaDTO dto) {
        gestorCompetencias.darAltaCompetencia(dto);
    }

    /** CU012: listado por nombre (criterio "contiene"). */
    @GetMapping
    public List<CompetenciaDTO> gestionar(@RequestParam(required = false) String nombre) {
        return gestorCompetencias.gestionarCompetencias(nombre);
    }
}
