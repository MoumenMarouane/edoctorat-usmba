package org.example.edoctora.repository.auth;

import org.example.edoctora.model.auth.UserGroups;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserGroupsRepository extends JpaRepository<UserGroups, Long> {
    List<UserGroups> findByUser_Id(Integer userId);

    boolean existsByUser_IdAndGroup_NameIgnoreCase(Integer userId, String name);
}
