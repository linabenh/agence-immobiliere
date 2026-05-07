package com.fst.immobilier.entity;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "utilisateurs")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;

    @Column(unique = true, nullable = false)
    private String email;

    // Correction cruciale : alignement du nom de colonne avec la base de données
    @Column(name = "password", nullable = false) 
    private String password;

    private String role;
    private String telephone;

    // Correction de l'erreur SQL "Field actif doesn't have a default value"
    @Column(nullable = false, columnDefinition = "tinyint(1) default 1")
    private boolean actif = true;

    // Initialisation des listes pour éviter les NullPointerException
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<RendezVous> rendezVous = new ArrayList<>();

    @OneToMany(mappedBy = "expediteur", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Message> messagesEnvoyes = new ArrayList<>();

    // Constructeur par défaut obligatoire pour JPA
    public Utilisateur() {}

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public List<RendezVous> getRendezVous() { return rendezVous; }
    public void setRendezVous(List<RendezVous> rendezVous) { this.rendezVous = rendezVous; }

    public List<Message> getMessagesEnvoyes() { return messagesEnvoyes; }
    public void setMessagesEnvoyes(List<Message> messagesEnvoyes) { this.messagesEnvoyes = messagesEnvoyes; }
}