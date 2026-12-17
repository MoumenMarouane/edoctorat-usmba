package org.example.edoctora.repository.candidat;

import org.example.edoctora.model.candidat.Diplome;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DiplomeRepository extends JpaRepository<Diplome, Long> {
    List<Diplome> findByCandidat_IdOrderByDateCommissionDesc(Long candidatId);

    Optional<Diplome> findByIdAndCandidat_Id(Long id, Long candidatId);
}
