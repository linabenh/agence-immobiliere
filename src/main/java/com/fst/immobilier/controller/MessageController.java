package com.fst.immobilier.controller;

import com.fst.immobilier.entity.*;
import com.fst.immobilier.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.Optional;

@Controller
public class MessageController {

    @Autowired private MessageRepository messageRepository;
    @Autowired private BienRepository bienRepository;
    @Autowired private UtilisateurRepository utilisateurRepository;

    @PostMapping("/messages/envoyer")
    public String envoyer(@RequestParam Long bienId, @RequestParam String contenu, Principal principal) {
        Optional<Utilisateur> userOpt = utilisateurRepository.findByEmail(principal.getName());
        Optional<Bien> bienOpt = bienRepository.findById(bienId);

        if (userOpt.isPresent() && bienOpt.isPresent()) {
            Message msg = new Message();
            msg.setContenu(contenu);
            msg.setExpediteur(userOpt.get());
            msg.setBien(bienOpt.get());
            messageRepository.save(msg);
            return "redirect:/biens/" + bienId + "?success=msg";
        }
        return "redirect:/biens?error=send_failed";
    }

    // NOUVELLE ACTION : Réponse de l'agent
    @PostMapping("/messages/repondre")
    public String repondre(@RequestParam Long messageId, @RequestParam String contenuReponse, Principal principal) {
        Message msgOriginal = messageRepository.findById(messageId).orElse(null);
        Utilisateur agent = utilisateurRepository.findByEmail(principal.getName()).orElse(null);

        if (msgOriginal != null && agent != null) {
            Message reponse = new Message();
            reponse.setContenu(contenuReponse);
            reponse.setExpediteur(agent);
            reponse.setDestinataire(msgOriginal.getExpediteur()); // On répond à l'expéditeur initial
            reponse.setBien(msgOriginal.getBien());
            messageRepository.save(reponse);
            return "redirect:/messages/liste?success=replied";
        }
        return "redirect:/messages/liste?error";
    }

    @GetMapping("/messages/liste")
    public String listeMessagesAgent(Model model) {
        model.addAttribute("messages", messageRepository.findAllByOrderByDateEnvoiDesc());
        return "agent/messages"; 
    }

    @GetMapping("/mes-messages")
    public String mesMessagesClient(Model model, Principal principal) {
        Utilisateur client = utilisateurRepository.findByEmail(principal.getName()).orElse(null);
        if (client != null) {
            // Affiche les messages envoyés ET reçus par le client
            model.addAttribute("messages", messageRepository.findAllByOrderByDateEnvoiDesc()); 
        }
        return "client/mes_messages";
    }
}