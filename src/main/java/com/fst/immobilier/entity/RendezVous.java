package com.fst.immobilier.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class RendezVous {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateHeure;
    private String statut = "EN_ATTENTE";

    @ManyToOne
    private Utilisateur client;

    @ManyToOne
    private Bien bien;

    // --- GETTERS & SETTERS (OBLIGATOIRES SANS LOMBOK) ---
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public Utilisateur getClient() { return client; }
    public void setClient(Utilisateur client) { this.client = client; }

    public Bien getBien() { return bien; }
    public void setBien(Bien bien) { this.bien = bien; }
}