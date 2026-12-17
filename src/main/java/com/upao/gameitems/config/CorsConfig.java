package com.upao.gameitems.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final PropiedadesApp propiedades;

    public CorsConfig(PropiedadesApp propiedades) {
        this.propiedades = propiedades;
    }

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/**")
                .allowedOrigins(propiedades.cors().origenPermitido())
                .allowedMethods("GET", "POST", "OPTIONS");
    }
}
