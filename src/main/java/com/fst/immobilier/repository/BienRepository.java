package com.fst.immobilier.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.fst.immobilier.entity.Bien;

/**
 * Repository pour l'entité Bien.
 * L'extension de JpaSpecificationExecutor est indispensable pour 
 * le moteur de recherche multicritères exigé par le CDC (5 pts).
 */
@Repository
public interface BienRepository extends JpaRepository<Bien, Long>, JpaSpecificationExecutor<Bien> {

}