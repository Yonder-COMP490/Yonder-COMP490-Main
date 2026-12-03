package com.yonder.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yonder.backend.models.Categorie2;

public interface Categorie2Repository extends JpaRepository<Categorie2, Long> {
    //It inherits Save and FindbyId from JpaRepository. 
}