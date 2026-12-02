package com.yonder.backend.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.yonder.backend.models.User2;

public interface User2Repository extends JpaRepository<User2, Long> {
    Optional<User2> findByEmail(String email); //JpaRepository provides operations like save, findById and deleteById.
} 