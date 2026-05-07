package com.fst.immobilier.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Définit le chemin vers ton dossier uploads
        Path uploadDir = Paths.get("./uploads/local");
        String uploadPath = uploadDir.toFile().getAbsolutePath();
        
        // Crée le lien : toute URL commençant par /uploads/ 
        // ira chercher le fichier dans le dossier physique
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:/" + uploadPath + "/");
    }
}