package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.Ced;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CedRepository extends JpaRepository<Ced, Long> {
    Optional<Ced> findByDirecteur_Id(Long professeurId);
}
