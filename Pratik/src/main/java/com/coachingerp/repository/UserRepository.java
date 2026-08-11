package com.coachingerp.repository;

import com.coachingerp.entity.Role;
import com.coachingerp.entity.users;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<users, Long> {
    Optional<users> findByUsernameIgnoreCase(String username);


    long countByRoleAndActiveTrue(Role role);
    List<users> findByRoleAndActiveTrue(Role role);
    List<users> findByRole(Role role);
}
