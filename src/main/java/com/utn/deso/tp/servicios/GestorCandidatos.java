package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CandidatosDAO;
import com.utn.deso.tp.dto.CandidatoDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestorCandidatos {

    private final CandidatosDAO candidatosDAO;

    public GestorCandidatos(CandidatosDAO candidatosDAO) {
        this.candidatosDAO = candidatosDAO;
    }

    public List<CandidatoDTO> buscarCandidatos(String apellido, String nombre, String nroCandidato) {
        return candidatosDAO.buscarCandidatos(apellido, nombre, nroCandidato).stream()
                .map(candidato -> {
                    CandidatoDTO dto = new CandidatoDTO();
                    dto.setNroCandidato(candidato.getNroCandidato());
                    dto.setApellido(candidato.getApellido());
                    dto.setNombre(candidato.getNombre());
                    dto.setTipoDocumento(candidato.getTipoDocumento());
                    dto.setNroDocumento(candidato.getNroDocumento());
                    dto.setFechaNacimiento(candidato.getFechaNacimiento());
                    dto.setGenero(candidato.getGenero());
                    dto.setNacionalidad(candidato.getNacionalidad());
                    dto.setEmail(candidato.getEmail());
                    return dto;
                })
                .toList();
    }
}
