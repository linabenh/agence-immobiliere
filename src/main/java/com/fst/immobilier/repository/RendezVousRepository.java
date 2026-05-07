package com.fst.immobilier.repository;

import com.fst.immobilier.entity.RendezVous;
import com.fst.immobilier.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {
    
    // Affiche le planning global pour l'Agent
    List<RendezVous> findAllByOrderByDateHeureAsc();
    
    // Affiche les rendez-vous d'un client spécifique
    List<RendezVous> findByClientOrderByDateHeureAsc(Utilisateur client);
}