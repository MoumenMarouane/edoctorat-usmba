package org.example.edoctora.repository.candidat;

import org.example.edoctora.model.candidat.Postuler;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostulerRepository extends JpaRepository<Postuler, Long> {
    List<Postuler> findBySujet_Professeur_IdOrderByIdAsc(Long professeurId);

    List<Postuler> findBySujet_Professeur_LaboIdOrderByIdAsc(Long laboratoireId);

    List<Postuler> findByCandidat_IdOrderByIdAsc(Long candidatId);

    boolean existsByCandidat_IdAndSujet_Id(Long candidatId, Long sujetId);

    boolean existsBySujet_Id(Long sujetId);
}
