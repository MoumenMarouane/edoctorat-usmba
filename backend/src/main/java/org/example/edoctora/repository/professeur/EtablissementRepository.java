package org.example.edoctora.repository.professeur;

import org.example.edoctora.model.professeur.Etablissement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtablissementRepository extends JpaRepository<Etablissement, String> {
    List<Etablissement> findAllByOrderByNomEtablissementAsc();
}
