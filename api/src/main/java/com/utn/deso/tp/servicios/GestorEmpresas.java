package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.EmpresaDAO;
import com.utn.deso.tp.dto.EmpresaDTO;
import com.utn.deso.tp.entidad.puestos.Empresa;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Soporte para CU009: mantiene las empresas que puede seleccionar el alta de puesto.
 */
@Service
@RequiredArgsConstructor
public class GestorEmpresas {

    private final EmpresaDAO empresaDAO;

    @Transactional(readOnly = true)
    public List<EmpresaDTO> listar() {
        return empresaDAO.findAllByOrderByRazonSocialAsc().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public void darAlta(EmpresaDTO dto) {
        if (dto == null) {
            throw new ValidacionException(List.of("Los datos de la empresa son obligatorios"));
        }
        List<String> errores = new ArrayList<>();
        if (esVacio(dto.getRazonSocial())) {
            errores.add("El campo Razón Social es obligatorio");
        }
        if (esVacio(dto.getCuit())) {
            errores.add("El campo CUIT es obligatorio");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        String razonSocial = normalizar(dto.getRazonSocial());
        if (empresaDAO.findByRazonSocialIgnoreCase(razonSocial).isPresent()) {
            throw new ReglaNegocioException("La empresa ya existe");
        }

        Empresa empresa = new Empresa();
        empresa.setRazonSocial(razonSocial);
        empresa.setCuit(normalizar(dto.getCuit()));
        empresaDAO.save(empresa);
    }

    private EmpresaDTO convertirADTO(Empresa empresa) {
        EmpresaDTO dto = new EmpresaDTO();
        dto.setId(empresa.getId());
        dto.setRazonSocial(empresa.getRazonSocial());
        dto.setCuit(empresa.getCuit());
        return dto;
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
