package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dto.FactorDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.Factor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GestorFactores {
    private final FactorDAO factorDAO;
    private final CompetenciaDAO competenciaDAO;
  //  private final GestorAuditoria gestorAuditoria;

    void gestionarFactores(){
        if (competenciaDAO.buscarPorCriterio(null).isEmpty()){
            throw new IllegalArgumentException("Para gestionar factores debe existir por lo menos una competencia. ");
        }
    }

    void darAltaFactor(FactorDTO dto){
        //se validan los datos obligatorios
        if (dto == null
                || dto.getCodigo() == null || dto.getCodigo().isBlank()
                || dto.getNombre() == null || dto.getNombre().isBlank()
                || dto.getDescripcion() == null || dto.getDescripcion().isBlank()
                || dto.getNombreCompetencia() == null || dto.getNombreCompetencia().isBlank()
                || dto.getNroOrden() == null) {
            throw new IllegalArgumentException("Todos los campos del factor son obligatorios.");
        }

        //s busca a q comptenecia esta asociada

        List<Competencia>competencias= competenciaDAO.buscarPorCriterio(dto.getNombreCompetencia());
        if(competencias.isEmpty()) {
            throw new IllegalArgumentException("La competencia seleccionada no existe. ");

        }

        Competencia competencia=competencias.get(0);

        String codigoUpper= dto.getCodigo().trim().toUpperCase();
        String nombreUpper=dto.getNombre().trim().toUpperCase();

        //revisa q no exista ya ese factor

        boolean yaExisteCodigoONombre=factorDAO.buscarPorCriterio(null, null).stream()
                .filter(f->!Boolean.TRUE.equals(f.getEliminado()))
                .anyMatch(f->f.getCodigo().equalsIgnoreCase(codigoUpper)|| f.getNombre().equalsIgnoreCase(nombreUpper));
        if (yaExisteCodigoONombre){
            throw new IllegalArgumentException("El codigo o nombre del factor ya existe");

        }

        boolean existeOrdenEnCompetencia= competencia.getFactores().stream()
                .filter(f-> !Boolean.TRUE.equals(f.getEliminado()))
                .anyMatch(f->f.getNroOrden().equals(dto.getNroOrden())); //?????
        if (existeOrdenEnCompetencia){
            throw new IllegalArgumentException("El numero de orden ya está en uso para esta competencia. ");
        }
        // 4. Crear entidad y persistir
        Factor nuevoFactor = new Factor();
        nuevoFactor.setCodigo(codigoUpper);
        nuevoFactor.setNombre(nombreUpper);
        nuevoFactor.setDescripcion(dto.getDescripcion().trim().toUpperCase());
        nuevoFactor.setNroOrden(dto.getNroOrden());
        nuevoFactor.setEliminado(false);

        competencia.getFactores().add(nuevoFactor);
        factorDAO.guardar(nuevoFactor);
        competenciaDAO.actualizar(competencia);
    }

}
