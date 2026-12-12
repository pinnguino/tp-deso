package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.UsuarioDAO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Usuario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

/**
 * Carga los usuarios iniciales del perfil dev (application-dev.properties). Los que ya existen no se
 * modifican, y los que no tienen contraseña definida no se crean.
 */
@Slf4j
@Component
@Profile("dev")
public class CargadorUsuariosIniciales implements ApplicationRunner {

    private static final String PREFIJO = "app.usuarios-iniciales";

    private final UsuarioDAO usuarioDAO;
    private final Environment environment;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public CargadorUsuariosIniciales(UsuarioDAO usuarioDAO, Environment environment) {
        this.usuarioDAO = usuarioDAO;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Map<String, Entrada> usuarios = Binder.get(environment)
                .bind(PREFIJO, Bindable.mapOf(String.class, Entrada.class))
                .orElse(Map.of());
        usuarios.forEach((nombre, entrada) -> {
            String usuario = nombre.trim().toUpperCase(Locale.ROOT);
            if (entrada.getContrasenia() == null || entrada.getContrasenia().isBlank()) {
                log.warn("Usuario inicial {} sin contraseña en application-dev.properties: no se crea", usuario);
                return;
            }
            if (usuarioDAO.buscarPorNombre(usuario) != null) {
                return;
            }
            Usuario nuevo = new Usuario();
            nuevo.setNombreUsuario(usuario);
            nuevo.setTipoUsuario(entrada.getTipo());
            nuevo.setContraseniaHash(encoder.encode(entrada.getContrasenia()));
            usuarioDAO.guardar(nuevo);
        });
    }

    public static class Entrada {
        private String tipo;
        private String contrasenia;

        public String getTipo() {
            return tipo;
        }

        public void setTipo(String tipo) {
            this.tipo = tipo;
        }

        public String getContrasenia() {
            return contrasenia;
        }

        public void setContrasenia(String contrasenia) {
            this.contrasenia = contrasenia;
        }
    }
}
