package com.utn.deso.tp.dao;

import com.utn.deso.tp.entidad.usuariosycandidatos.RegistroAuditoria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * [STUB] Reemplazar por el DAO real de Karen.
 * Registra la operación en el log con datos de ejemplo hasta que exista la persistencia de auditoría.
 */
@Component
public class AuditoriaDAO {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaDAO.class);

    public void guardar(RegistroAuditoria registro) {
        log.info("[STUB auditoría] {}", registro);
    }
}
