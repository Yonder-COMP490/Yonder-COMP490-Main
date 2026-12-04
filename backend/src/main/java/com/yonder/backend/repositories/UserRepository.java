package com.yonder.backend.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.yonder.backend.models.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email); //JpaRepository provides operations like save, findById and deleteById.
} 