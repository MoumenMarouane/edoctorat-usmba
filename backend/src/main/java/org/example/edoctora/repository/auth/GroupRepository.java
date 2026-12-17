package org.example.edoctora.repository.auth;

import org.example.edoctora.model.auth.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, Integer> {
    Optional<Group> findByNameIgnoreCase(String name);
}
