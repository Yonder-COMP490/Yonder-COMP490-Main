package com.yonder.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yonder.backend.models.Categorie;


/**
 * Class name: CategorieRepository
 * Date: 12/04/2026
 * Programmer: Christian Bartle
 * 
 * Description: Handles database access for User categories using Spring data.
 * Maps rows from the Categorie table to categorie objects and inserts new categories when an User is created, as they are promped for the 5 different categories when registering.
 *
 * Functions:
 * - JpaRepository provides operations like save, findById and deleteById by default.
 * */

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    //It inherits Save and FindbyId from JpaRepository. 
}