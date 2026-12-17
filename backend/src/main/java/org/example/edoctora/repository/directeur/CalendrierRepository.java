package org.example.edoctora.repository.directeur;

import org.example.edoctora.model.directeur.Calendrier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CalendrierRepository extends JpaRepository<Calendrier, Integer> {
    Optional<Calendrier> findByActionIgnoreCase(String action);

    List<Calendrier> findAllByOrderByIdAsc();
}
