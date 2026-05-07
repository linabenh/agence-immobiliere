package com.fst.immobilier.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fst.immobilier.entity.Bien;
import com.fst.immobilier.entity.PhotoBien;
import com.fst.immobilier.repository.BienRepository;
import com.fst.immobilier.repository.PhotoBienRepository;

import jakarta.transaction.Transactional;

@Service
public class BienService {

    @Autowired
    private BienRepository bienRepository;

    @Autowired
    private PhotoBienRepository photoRepository;

    @Value("${upload.directory:uploads/local}")
    private String uploadDir;

    // --- LECTURE ---
    public List<Bien> getAllBiens() {
        return bienRepository.findAll();
    }

    public Bien getBienById(Long id) {
        return bienRepository.findById(id).orElse(null);
    }

    // --- CRÉATION & MODIFICATION (Gestion Multi-Photos) ---
    @Transactional
    public void saveBien(Bien bien, MultipartFile[] imageFiles) throws IOException {
        // 1. Sauvegarde initiale du bien
        Bien savedBien = bienRepository.save(bien);

        // 2. Gestion des fichiers images
        if (imageFiles != null && imageFiles.length > 0) {
            
            // On calcule l'ordre en fonction des photos existantes
            int currentPhotoCount = (savedBien.getPhotos() != null) ? savedBien.getPhotos().size() : 0;
            int ordre = currentPhotoCount + 1;

            for (MultipartFile file : imageFiles) {
                if (!file.isEmpty()) {
                    // Limite de taille (5Mo)
                    if (file.getSize() > 5 * 1024 * 1024) {
                        throw new IOException("Fichier trop lourd : " + file.getOriginalFilename());
                    }

                    Path uploadPath = Paths.get(uploadDir);
                    if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                    }

                    // Nom unique UUID
                    String originalName = file.getOriginalFilename();
                    String extension = (originalName != null && originalName.contains(".")) ? 
                                     originalName.substring(originalName.lastIndexOf(".")) : "";
                    
                    String fileName = UUID.randomUUID().toString() + extension;
                    Path filePath = uploadPath.resolve(fileName);
                    
                    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                    // 3. Création de l'entité PhotoBien
                    PhotoBien photo = new PhotoBien();
                    photo.setUrl(fileName);
                    photo.setBien(savedBien);
                    photo.setOrdre(ordre);
                    
                    // Principale si c'est la première
                    photo.setPrincipale(ordre == 1); 

                    photoRepository.save(photo);
                    ordre++;
                }
            }
        }
    }

    // --- SUPPRESSION D'UNE SEULE PHOTO ---
    @Transactional
    public void deletePhoto(Long photoId) {
        photoRepository.findById(photoId).ifPresent(p -> {
            try {
                // Suppression physique du fichier
                Path filePath = Paths.get(uploadDir).resolve(p.getUrl());
                Files.deleteIfExists(filePath);
                
                Bien bienConcerne = p.getBien();
                boolean etaitPrincipale = p.isPrincipale();
                
                // Suppression de la ligne en base
                photoRepository.delete(p);
                
                // OPTIONNEL : Si on a supprimé la photo principale, on en choisit une autre
                if (etaitPrincipale && bienConcerne != null && !bienConcerne.getPhotos().isEmpty()) {
                    PhotoBien nouvellePrincipale = bienConcerne.getPhotos().get(0);
                    if (!nouvellePrincipale.getId().equals(photoId)) { // Sécurité
                        nouvellePrincipale.setPrincipale(true);
                        photoRepository.save(nouvellePrincipale);
                    }
                }
                
            } catch (IOException e) {
                System.err.println("Erreur suppression fichier : " + e.getMessage());
            }
        });
    }

    // --- SUPPRESSION DU BIEN COMPLET (CORRIGÉ) ---
    @Transactional
    public void deleteBien(Long id) {
        Bien bien = getBienById(id);
        if (bien != null) {
            // 1. Nettoyage physique des fichiers
            if (bien.getPhotos() != null) {
                for (PhotoBien p : bien.getPhotos()) {
                    try {
                        Files.deleteIfExists(Paths.get(uploadDir).resolve(p.getUrl()));
                    } catch (IOException e) {
                        System.err.println("Impossible de supprimer : " + p.getUrl());
                    }
                }
            }
            // 2. Suppression en base de données
            // Note : Spring Data JPA gère la suppression des PhotoBien en cascade 
            // si tu as mis orphanRemoval=true ou CascadeType.ALL dans ton entité Bien.
            bienRepository.deleteById(id); 
        }
    }
}