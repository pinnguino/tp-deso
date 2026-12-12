package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.EmpresaDAO;
import com.utn.deso.tp.dto.EmpresaDTO;
import com.utn.deso.tp.entidad.puestos.Empresa;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorEmpresasTest {

    @Mock
    private EmpresaDAO empresaDAO;

    private GestorEmpresas gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorEmpresas(empresaDAO);
    }

    @Test
    void listarMapeaLaRazonSocialYElCuit() {
        Empresa empresa = new Empresa();
        empresa.setId(1L);
        empresa.setRazonSocial("ACME");
        empresa.setCuit("30-11111111-1");
        when(empresaDAO.findAllByOrderByRazonSocialAsc()).thenReturn(List.of(empresa));

        List<EmpresaDTO> resultado = gestor.listar();

        assertEquals(1, resultado.size());
        assertEquals("ACME", resultado.get(0).getRazonSocial());
        assertEquals("30-11111111-1", resultado.get(0).getCuit());
    }

    @Test
    void darAltaNormalizaYGuarda() {
        when(empresaDAO.findByRazonSocialIgnoreCase("ACME")).thenReturn(Optional.empty());

        gestor.darAlta(new EmpresaDTO(null, " acme ", "30-11111111-1"));

        verify(empresaDAO).save(any(Empresa.class));
    }

    @Test
    void darAltaRechazaDuplicados() {
        Empresa existente = new Empresa();
        existente.setRazonSocial("ACME");
        when(empresaDAO.findByRazonSocialIgnoreCase("ACME")).thenReturn(Optional.of(existente));

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darAlta(new EmpresaDTO(null, "acme", "30-11111111-1")));

        assertEquals("La empresa ya existe", excepcion.getMessage());
        verify(empresaDAO, never()).save(any());
    }

    @Test
    void darAltaInformaCamposObligatorios() {
        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> gestor.darAlta(new EmpresaDTO()));

        assertEquals(2, excepcion.getErrores().size());
    }
}
