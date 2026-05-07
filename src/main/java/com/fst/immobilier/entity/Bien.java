package com.fst.immobilier.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Bien {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String reference;

    @Enumerated(EnumType.STRING)
    private TypeBien type; 

    private String titre;
    
    @Column(columnDefinition = "TEXT")
    private String description;

    private double surface;
    private int nbPieces;

    @Column(precision = 15, scale = 3)
    private BigDecimal prix;

    private String ville;
    private String adresse;

    @Enumerated(EnumType.STRING)
    private StatutBien statut = StatutBien.BROUILLON;

    // --- RELATIONS ---

    // Ajout de @JsonIgnore pour éviter les boucles infinies lors de l'export JSON pour le calendrier
    @OneToMany(mappedBy = "bien", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<PhotoBien> photos = new ArrayList<>();

    // Relation inverse pour les rendez-vous (nécessaire pour la cohérence JPA)
    @OneToMany(mappedBy = "bien", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<RendezVous> rendezVous = new ArrayList<>();

    // --- CONSTRUCTEURS ---
    public Bien() {}

    // --- MÉTHODES UTILITAIRES POUR LES PHOTOS ---
    public void addPhoto(PhotoBien photo) {
        photos.add(photo);
        photo.setBien(this);
    }

    public void removePhoto(PhotoBien photo) {
        photos.remove(photo);
        photo.setBien(null);
    }

    // --- GETTERS ET SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public TypeBien getType() { return type; }
    public void setType(TypeBien type) { this.type = type; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getSurface() { return surface; }
    public void setSurface(double surface) { this.surface = surface; }

    public int getNbPieces() { return nbPieces; }
    public void setNbPieces(int nbPieces) { this.nbPieces = nbPieces; }

    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public StatutBien getStatut() { return statut; }
    public void setStatut(StatutBien statut) { this.statut = statut; }

    public List<PhotoBien> getPhotos() { return photos; }
    public void setPhotos(List<PhotoBien> photos) { this.photos = photos; }

    public List<RendezVous> getRendezVous() { return rendezVous; }
    public void setRendezVous(List<RendezVous> rendezVous) { this.rendezVous = rendezVous; }
}