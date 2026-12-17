package org.example.edoctora.repository.candidat;

import org.example.edoctora.model.candidat.Candidat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CandidatRepository extends JpaRepository<Candidat, Long> {
    Optional<Candidat> findByUser_Id(Integer userId);

    boolean existsByCneIgnoreCase(String cne);

    boolean existsByCinIgnoreCase(String cin);
}
