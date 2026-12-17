package org.example.edoctora.repository.candidat;

import org.example.edoctora.model.candidat.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByCandidat_IdOrderByIdDesc(Long candidatId);

    boolean existsByCandidat_IdAndCommission_IdAndSujet_IdAndTypeIgnoreCase(
            Long candidatId,
            Long commissionId,
            Long sujetId,
            String type);

    boolean existsByCommission_Id(Long commissionId);
}
