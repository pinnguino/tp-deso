package com.utn.deso.tp.servicios;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * CU032: ejecuta periódicamente la finalización de cuestionarios vencidos.
 */
@Component
@Profile("!test")
@RequiredArgsConstructor
public class ProgramadorCuestionarios {

    private final GestorCuestionarios gestorCuestionarios;

    @Scheduled(fixedDelayString = "${app.cuestionario.finalizacion-ms:300000}")
    public void finalizarCuestionariosVencidos() {
        gestorCuestionarios.finalizarCuestionariosVencidos();
    }
}
