package com.fst.immobilier.repository;

import com.fst.immobilier.entity.Bien;
import com.fst.immobilier.dto.BienSearchDTO;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class BienSpecification {
    public static Specification<Bien> getSpecifications(BienSearchDTO dto) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (dto.getVille() != null && !dto.getVille().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("ville")), "%" + dto.getVille().toLowerCase() + "%"));
            }
            if (dto.getType() != null) {
                predicates.add(cb.equal(root.get("type"), dto.getType()));
            }
            if (dto.getPrixMax() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("prix"), dto.getPrixMax()));
            }
            // Tu pourras ajouter les autres prédicats ici (surface, nbPieces...)

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}