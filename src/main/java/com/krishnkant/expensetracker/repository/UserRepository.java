package com.krishnkant.expensetracker.repository;

import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.Status;
import com.krishnkant.expensetracker.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByPublicId(String publicId);

    long countByStatus(Status status);

    Page<User> findByStatus(Status status, Pageable pageable);

    Page<User> findByUsernameContainingIgnoreCase(String username, Pageable pageable);

    Page<User> findByStatusAndUsernameContainingIgnoreCase(
            Status status,
            String username,
            Pageable pageable
    );

}