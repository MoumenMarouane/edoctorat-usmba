package org.example.edoctora.repository.candidat;

import org.example.edoctora.model.candidat.Pays;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaysRepository extends JpaRepository<Pays, Long> {
    Optional<Pays> findByNomIgnoreCase(String nom);

    List<Pays> findAllByOrderByNomAsc();
}
