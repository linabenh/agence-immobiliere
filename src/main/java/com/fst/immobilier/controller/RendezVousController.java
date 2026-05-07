package com.fst.immobilier.controller;

import com.fst.immobilier.entity.*;
import com.fst.immobilier.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class RendezVousController {

    @Autowired private RendezVousRepository rendezvousRepository;
    @Autowired private BienRepository bienRepository;
    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private MessageRepository messageRepository;

    @PostMapping("/rendezvous/reserver")
    public String reserver(@RequestParam Long bienId, 
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateHeure, 
                           Principal principal) {
        
        if (principal == null) return "redirect:/login";

        Utilisateur client = utilisateurRepository.findByEmail(principal.getName()).orElse(null);
        Bien bien = bienRepository.findById(bienId).orElse(null);

        if (client != null && bien != null) {
            RendezVous rdv = new RendezVous();
            rdv.setClient(client);
            rdv.setBien(bien);
            rdv.setDateHeure(dateHeure);
            rdv.setStatut("EN_ATTENTE"); 
            rendezvousRepository.save(rdv);
            return "redirect:/biens/" + bienId + "?success=rdv";
        }
        return "redirect:/biens?error=rdv_failed";
    }

    @GetMapping("/agent/rendezvous")
    public String listeRendezVousAgent(Model model) {
        List<RendezVous> listeBrute = rendezvousRepository.findAllByOrderByDateHeureAsc();
        List<RendezVous> listeValide = listeBrute.stream()
                .filter(r -> r.getBien() != null && r.getClient() != null)
                .collect(Collectors.toList());

        model.addAttribute("lesRendezVous", listeValide);
        return "agent/liste_rdv";
    }

    @PostMapping("/agent/rendezvous/statut")
    public String changerStatut(@RequestParam Long id, @RequestParam String action, Principal principal) {
        RendezVous rdv = rendezvousRepository.findById(id).orElse(null);
        Utilisateur agent = (principal != null) ? utilisateurRepository.findByEmail(principal.getName()).orElse(null) : null;
        
        if (rdv != null) {
            String nouveauStatut = "accepter".equals(action) ? "ACCEPTE" : "REFUSE";
            rdv.setStatut(nouveauStatut);
            rendezvousRepository.save(rdv);

            // Création de la notification adaptée à votre entité Message (uniquement contenu)
            Message notification = new Message();
            notification.setExpediteur(agent);
            notification.setDestinataire(rdv.getClient());
            notification.setBien(rdv.getBien());
            
            String labelStatut = "accepter".equals(action) ? "CONFIRMÉE" : "REFUSÉE";
            String dateFormatee = rdv.getDateHeure().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            
            // On construit un contenu clair puisque vous n'avez pas de champ 'sujet'
            String texteNotification = "NOTIFICATION SYSTEME - MISE À JOUR DE VISITE\n" +
                                       "Bien : " + rdv.getBien().getTitre() + "\n" +
                                       "Statut : Votre demande pour le " + dateFormatee + " a été " + labelStatut + ".";
            
            notification.setContenu(texteNotification);
            notification.setDateEnvoi(LocalDateTime.now());
            
            messageRepository.save(notification);
        }
        
        return "redirect:/agent/rendezvous";
    }
}