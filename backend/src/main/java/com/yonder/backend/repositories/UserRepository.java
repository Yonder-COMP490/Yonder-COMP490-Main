package com.yonder.backend.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.yonder.backend.models.User;

/**
 * Class name: UserRepository
 * Date: 12/04/2026
 * Programmer: Christian Bartle
 * 
 * Description: Handles database access for User records using Spring data.
 * Maps rows from the user table to user objects and inserts new Users.
 *
 * Functions:
 * - JpaRepository provides operations like save, findById and deleteById by default, thus this repository no longer needs the previous implementation of findByid, or saveUser. 
} 
 * */

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email); //JpaRepository provides operations like save, findById and deleteById.
} 