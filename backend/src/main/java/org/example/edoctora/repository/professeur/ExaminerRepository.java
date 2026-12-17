package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.Examiner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExaminerRepository extends JpaRepository<Examiner, Long> {
    List<Examiner> findByCandidat_IdAndPublierTrueOrderByIdAsc(Long candidatId);

    List<Examiner> findByCandidat_IdAndDecisionIgnoreCaseAndPublierTrue(Long candidatId, String decision);

    List<Examiner> findBySujet_Professeur_IdOrderByIdAsc(Long professeurId);

    List<Examiner> findBySujet_Professeur_LaboIdOrderByIdAsc(Long laboratoireId);

    List<Examiner> findByCommission_IdOrderByIdAsc(Long commissionId);

    List<Examiner> findBySujet_IdOrderByIdAsc(Long sujetId);

    Optional<Examiner> findFirstByCommission_IdAndSujet_IdAndCandidat_Id(
            Long commissionId,
            Long sujetId,
            Long candidatId);

    boolean existsBySujet_Id(Long sujetId);
}
