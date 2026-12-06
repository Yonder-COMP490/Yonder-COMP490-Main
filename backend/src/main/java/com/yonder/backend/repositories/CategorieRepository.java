package com.yonder.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yonder.backend.models.Categorie;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    //It inherits Save and FindbyId from JpaRepository. 
}