package com.fst.immobilier.dto;

import com.fst.immobilier.entity.TypeBien;
import java.math.BigDecimal;

public class BienSearchDTO {
    private String ville;
    private TypeBien type;
    private BigDecimal prixMax;

    // --- GETTERS (C'est ce qui manque pour corriger tes erreurs) ---
    
    public String getVille() {
        return ville;
    }

    public TypeBien getType() {
        return type;
    }

    public BigDecimal getPrixMax() {
        return prixMax;
    }

    // --- SETTERS (Indispensable pour que le formulaire fonctionne) ---

    public void setVille(String ville) {
        this.ville = ville;
    }

    public void setType(TypeBien type) {
        this.type = type;
    }

    public void setPrixMax(BigDecimal prixMax) {
        this.prixMax = prixMax;
    }
}