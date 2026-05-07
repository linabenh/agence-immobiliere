package com.fst.immobilier.repository;

import com.fst.immobilier.entity.Message;
import com.fst.immobilier.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    // Récupère tous les messages (Vue Agent)
    List<Message> findAllByOrderByDateEnvoiDesc();
    
    // Récupère les messages d'un expéditeur précis (Vue Client)
    List<Message> findByExpediteurOrderByDateEnvoiDesc(Utilisateur expediteur);
}