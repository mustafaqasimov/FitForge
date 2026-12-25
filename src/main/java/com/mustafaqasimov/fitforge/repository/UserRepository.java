package com.mustafaqasimov.fitforge.repository;

import com.mustafaqasimov.fitforge.entity.entities.User;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailAndActiveStatus(String email, ActiveStatus status);
    boolean existsByEmailAndActiveStatus(String email, ActiveStatus status);
    Optional<User> findByIdAndActiveStatus(Long id, ActiveStatus status);
}
