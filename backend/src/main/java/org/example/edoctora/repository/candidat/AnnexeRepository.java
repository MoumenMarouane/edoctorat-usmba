package org.example.edoctora.repository.candidat;

import org.example.edoctora.model.candidat.Annexe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnnexeRepository extends JpaRepository<Annexe, Long> {
    List<Annexe> findByDiplome_Id(Long diplomeId);

    Optional<Annexe> findByIdAndDiplome_Id(Long id, Long diplomeId);
}
