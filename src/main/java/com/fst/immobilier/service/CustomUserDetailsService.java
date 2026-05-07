package com.fst.immobilier.service;

import com.fst.immobilier.entity.Utilisateur;
import com.fst.immobilier.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1. Recherche de l'utilisateur en base de données
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'email : " + email));

        // 2. Sécurisation du rôle
        // On vérifie que le rôle n'est pas null avant de faire le .replace
        String roleBrut = (utilisateur.getRole() != null) ? utilisateur.getRole() : "ROLE_CLIENT";
        
        // Spring Security .roles("CLIENT") ajoute automatiquement "ROLE_" devant.
        // On retire donc le préfixe s'il existe en base pour éviter "ROLE_ROLE_CLIENT"
        String roleNettoye = roleBrut.replace("ROLE_", "");

        // 3. Construction de l'objet UserDetails attendu par Spring Security
        // Note : org.springframework.security.core.userdetails.User est utilisé ici
        return User.builder()
                .username(utilisateur.getEmail())
                .password(utilisateur.getPassword()) // Utilise bien getPassword() de votre entité
                .roles(roleNettoye)
                .build();
    }
}