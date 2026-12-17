package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.Laboratoire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LaboratoireRepository extends JpaRepository<Laboratoire, Long> {
    Optional<Laboratoire> findByDirecteur_Id(Long professeurId);

    List<Laboratoire> findByEtablissement_IdEtablissementOrderByNomLaboratoireAsc(String etablissementId);

    List<Laboratoire> findAllByOrderByNomLaboratoireAsc();
}
