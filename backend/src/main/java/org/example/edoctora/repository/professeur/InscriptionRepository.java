package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    List<Inscription> findByCandidat_IdOrderByDateDiposeDossierDesc(Long candidatId);

    List<Inscription> findBySujet_Professeur_IdOrderByIdAsc(Long professeurId);

    List<Inscription> findBySujet_Professeur_LaboIdOrderByIdAsc(Long laboratoireId);

    boolean existsByCandidat_Id(Long candidatId);

    boolean existsBySujet_Id(Long sujetId);
}
