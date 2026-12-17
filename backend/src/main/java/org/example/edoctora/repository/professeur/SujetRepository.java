package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.Sujet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface SujetRepository extends JpaRepository<Sujet, Long>, JpaSpecificationExecutor<Sujet> {
    List<Sujet> findByProfesseur_IdOrderByIdAsc(Long professeurId);

    List<Sujet> findByProfesseur_LaboIdOrderByIdAsc(Long laboratoireId);

    List<Sujet> findByProfesseur_LaboIdAndPublierTrueOrderByIdAsc(Long laboratoireId);

    Optional<Sujet> findByIdAndProfesseur_Id(Long id, Long professeurId);
}
