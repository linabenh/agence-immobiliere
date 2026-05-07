package com.fst.immobilier.repository;

import com.fst.immobilier.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    
    // Utilisé par CustomUserDetailsService pour le login
    Optional<Utilisateur> findByEmail(String email);
}