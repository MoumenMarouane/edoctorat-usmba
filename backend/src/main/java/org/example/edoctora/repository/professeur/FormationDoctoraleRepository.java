package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.FormationDoctorale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormationDoctoraleRepository extends JpaRepository<FormationDoctorale, Long> {
    List<FormationDoctorale> findAllByOrderByTitreAsc();
}
