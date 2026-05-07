package com.fst.immobilier.controller;

import com.fst.immobilier.entity.Utilisateur;
import com.fst.immobilier.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private UtilisateurService utilisateurService;

    /**
     * Affiche le formulaire d'inscription (inscription.html)
     */
    @GetMapping("/inscription")
    public String afficherInscription() {
        return "inscription";
    }

    /**
     * Traite les données envoyées par le formulaire d'inscription.
     * L'objet 'utilisateur' est automatiquement rempli par Spring grâce aux noms des champs HTML.
     */
    @PostMapping("/inscription")
    public String inscrireUtilisateur(Utilisateur utilisateur, Model model) {
        try {
            utilisateurService.inscrire(utilisateur);
            // Redirection vers la connexion avec un paramètre de succès
            return "redirect:/connexion?success";
        } catch (Exception e) {
            // En cas d'erreur (ex: email déjà utilisé), on renvoie le message à la page
            model.addAttribute("erreur", "Erreur : " + e.getMessage());
            return "inscription";
        }
    }

    /**
     * Affiche le formulaire de connexion (connexion.html)
     * Note : C'est Spring Security qui gère le POST de cette page automatiquement.
     */
    @GetMapping("/connexion")
    public String afficherConnexion() {
        return "connexion";
    }
}