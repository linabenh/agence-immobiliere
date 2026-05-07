package com.fst.immobilier.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "photo_bien") // Optionnel mais recommandé pour la clarté dans MySQL
public class PhotoBien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String url; // Nom du fichier stocké (UUID)

    private int ordre; // Pour trier les photos (1, 2, 3...)

    private boolean principale; // True si c'est l'image de couverture

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id", nullable = false)
    private Bien bien;

    // --- CONSTRUCTEURS ---
    public PhotoBien() {}

    // Constructeur complet utilisé par le Service pour une création rapide
    public PhotoBien(String url, Bien bien, int ordre, boolean principale) {
        this.url = url;
        this.bien = bien;
        this.ordre = ordre;
        this.principale = principale;
    }

    // --- GETTERS ET SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public int getOrdre() { return ordre; }
    public void setOrdre(int ordre) { this.ordre = ordre; }

    public boolean isPrincipale() { return principale; }
    public void setPrincipale(boolean principale) { this.principale = principale; }

    public Bien getBien() { return bien; }
    public void setBien(Bien bien) { this.bien = bien; }
}