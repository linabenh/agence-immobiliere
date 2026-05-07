package com.fst.immobilier.service;

import com.fst.immobilier.entity.Utilisateur;
import com.fst.immobilier.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UtilisateurService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    // Instance unique pour l'encodage
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Utilisateur inscrire(Utilisateur utilisateur) throws Exception {
        // 1. Unicité de l'email
        Optional<Utilisateur> existant = utilisateurRepository.findByEmail(utilisateur.getEmail());
        if (existant.isPresent()) {
            throw new Exception("Cet email est déjà utilisé.");
        }

        // 2. Vérification du mot de passe venant du formulaire
        // Si utilisateur.getPassword() est null, vérifiez <input name="password"> dans le HTML
        if (utilisateur.getPassword() == null || utilisateur.getPassword().isEmpty()) {
            throw new Exception("Le mot de passe ne peut pas être vide.");
        }

        // 3. Attribution du rôle par défaut
        if (utilisateur.getRole() == null || utilisateur.getRole().isEmpty()) {
            utilisateur.setRole("ROLE_CLIENT");
        }

        // 4. Cryptage du mot de passe
        String mdpCrypte = passwordEncoder.encode(utilisateur.getPassword());
        utilisateur.setPassword(mdpCrypte);

        return utilisateurRepository.save(utilisateur);
    }
}