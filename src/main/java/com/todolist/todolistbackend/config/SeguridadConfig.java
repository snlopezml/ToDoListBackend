package com.todolist.todolistbackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Seguridad de la API:
 * - Las contraseñas se cifran con BCrypt.
 * - Toda ruta /api/** exige sesión, menos registro e inicio de sesión.
 */
@Configuration
public class SeguridadConfig implements WebMvcConfigurer {

    private final AutenticacionInterceptor autenticacion;

    public SeguridadConfig(AutenticacionInterceptor autenticacion) {
        this.autenticacion = autenticacion;
    }

    @Bean
    public PasswordEncoder cifrador() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(autenticacion)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/registro", "/api/auth/login");
    }
}
