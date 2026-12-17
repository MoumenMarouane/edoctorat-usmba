package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.Commission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommissionRepository extends JpaRepository<Commission, Long> {
    List<Commission> findByLaboratoire_IdOrderByDateCommissionAscHeureAsc(Long laboratoireId);

    Optional<Commission> findByIdAndLaboratoire_Id(Long id, Long laboratoireId);
}
