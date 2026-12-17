package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.CommissionProfesseurs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommissionProfesseursRepository extends JpaRepository<CommissionProfesseurs, Long> {
    List<CommissionProfesseurs> findByProfesseur_IdOrderByCommission_DateCommissionAsc(Long professeurId);

    List<CommissionProfesseurs> findByCommission_IdOrderByIdAsc(Long commissionId);

    boolean existsByCommission_IdAndProfesseur_Id(Long commissionId, Long professeurId);

    long countByCommission_Id(Long commissionId);

    void deleteByCommission_Id(Long commissionId);
}
