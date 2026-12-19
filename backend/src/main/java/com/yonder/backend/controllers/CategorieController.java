package com.yonder.backend.controllers;

import com.yonder.backend.repositories.CategorieRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.yonder.backend.dto.CategorieResponse;
import com.yonder.backend.models.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.http.ResponseEntity;


import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//Almost the same as the regular controller, just slighly different for the testing of the spring data framework.
@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:5173") //needed or it wont accept the front end.

public class CategorieController {
    private final CategorieRepository categorieRepository;

public CategorieController(CategorieRepository categorieRepository) {
    this.categorieRepository = categorieRepository;
}

    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<CategorieResponse> getMyCategories(
        @AuthenticationPrincipal User user) {
        return categorieRepository.findById(user.getUserId())//not using a service, but the repsitory directly, since this is a simple get request.
            .map(category -> ResponseEntity.ok(
                new CategorieResponse( 
                    category.getMuseums(),
                    category.getRestaurants(),
                    category.getBeaches(),
                    category.getParks(), 
                    category.getMalls())))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
