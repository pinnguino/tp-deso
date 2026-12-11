package com.utn.deso.tp.config;

import com.utn.deso.tp.api.SesionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registra el portero de sesión para todos los endpoints salvo el login del consultor (CU001) y los del
 * candidato (CU026), que no usan token.
 */
@Configuration
public class ConfiguracionWeb implements WebMvcConfigurer {

    private final SesionInterceptor sesionInterceptor;

    public ConfiguracionWeb(SesionInterceptor sesionInterceptor) {
        this.sesionInterceptor = sesionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sesionInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/**", "/api/cuestionarios/**");
    }
}
