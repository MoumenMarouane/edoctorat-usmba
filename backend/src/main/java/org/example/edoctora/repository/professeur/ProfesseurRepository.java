package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.Professeur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfesseurRepository extends JpaRepository<Professeur, Long> {
    Optional<Professeur> findByUserId(Integer userId);

    List<Professeur> findByLaboIdOrderByIdAsc(Long laboratoireId);
}
