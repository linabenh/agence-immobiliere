package com.fst.immobilier.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fst.immobilier.entity.Bien;
import com.fst.immobilier.entity.StatutBien;
import com.fst.immobilier.dto.BienSearchDTO;
import com.fst.immobilier.repository.BienRepository;
import com.fst.immobilier.repository.BienSpecification;
import com.fst.immobilier.service.BienService;

@Controller
public class BienController {

    @Autowired
    private BienService bienService;
    
    @Autowired
    private BienRepository bienRepository;

    // --- LISTE DES BIENS (Filtrage automatique selon le rôle) ---
    @GetMapping("/biens")
    public String list(Model model, BienSearchDTO searchDTO) {
        Specification<Bien> spec = BienSpecification.getSpecifications(searchDTO);
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            // Un visiteur ne voit que les biens publiés
            spec = spec.and((root, query, cb) -> cb.equal(root.get("statut"), StatutBien.PUBLIE));
        }

        model.addAttribute("biens", bienRepository.findAll(spec));
        return "index";
    }

    // --- CONSULTATION DÉTAILLÉE (Accessible au public) ---
    @GetMapping("/biens/{id}")
    public String details(@PathVariable("id") Long id, Model model) {
        Bien bien = bienService.getBienById(id);
        
        // Sécurité : Si le bien n'existe pas
        if (bien == null) return "redirect:/biens";
        
        // Sécurité supplémentaire : Si un visiteur tente d'accéder à un brouillon via l'URL
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isVisitor = (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken);
        
        if (isVisitor && bien.getStatut() != StatutBien.PUBLIE) {
            return "redirect:/biens";
        }

        model.addAttribute("bien", bien);
        return "details";
    }

    // --- GESTION DES BIENS (Réservé aux Agents) ---
    @GetMapping("/formBiens")
    public String form(Model model) {
        model.addAttribute("bien", new Bien());
        return "formBiens";
    }

    @GetMapping("/edit")
    public String edit(@RequestParam("id") Long id, Model model) {
        Bien b = bienService.getBienById(id);
        model.addAttribute("bien", b);
        return "formBiens";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("bien") Bien bien, 
                       @RequestParam("imageFiles") MultipartFile[] imageFiles,
                       RedirectAttributes redirectAttributes) {
        try {
            bienService.saveBien(bien, imageFiles);
            redirectAttributes.addFlashAttribute("message", "Le bien a été enregistré avec succès !");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors du traitement des images.");
            return "redirect:/formBiens"; 
        }
        return "redirect:/biens";
    }

    @GetMapping("/delete")
    public String delete(@RequestParam("id") Long id) {
        bienService.deleteBien(id);
        return "redirect:/biens";
    }

    @GetMapping("/deletePhoto/{id}")
    public String deletePhoto(@PathVariable("id") Long id, @RequestParam("bienId") Long bienId) {
        bienService.deletePhoto(id);
        return "redirect:/edit?id=" + bienId;
    }

    // --- SERVEUR DE FICHIERS (Pour afficher les images) ---
    @GetMapping("/uploads/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        try {
            Path file = Paths.get("uploads/local").resolve(filename);
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, Files.probeContentType(file))
                        .body(resource);
            }
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
        return ResponseEntity.notFound().build();
    }
}