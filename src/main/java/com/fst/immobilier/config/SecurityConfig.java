package com.fst.immobilier.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Désactivé pour faciliter les tests et uploads
            
            .authorizeHttpRequests(auth -> auth
                // 1. ACCÈS PUBLIC : Tout le monde peut voir l'accueil et les détails d'un bien
                .requestMatchers("/", "/biens", "/biens/{id}", "/inscription", "/connexion", "/uploads/**", "/css/**", "/js/**").permitAll()
                
                // 2. ACCÈS CLIENT : Envoyer un message nécessite d'être connecté
                .requestMatchers("/messages/envoyer").authenticated()
                
                // 3. ACCÈS AGENT : Gestion des biens et lecture des messages
                .requestMatchers("/formBiens", "/save", "/edit/**", "/delete/**", "/deletePhoto/**", "/messages/liste").hasRole("AGENT")
                
                // 4. PAR DÉFAUT : Tout le reste demande une authentification
                .anyRequest().authenticated()
            )
            
            .formLogin(form -> form
                .loginPage("/connexion")           
                .loginProcessingUrl("/connexion")  
                .usernameParameter("email")        
                .passwordParameter("motDePasse")   
                .defaultSuccessUrl("/biens", true) 
                .permitAll()
            )
            
            .logout(logout -> logout
                .logoutSuccessUrl("/biens?logout") 
                .permitAll()
            )
            
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/biens?error=403") 
            );

        return http.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}