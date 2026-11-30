package com.yonder.backend.controllers;

import com.yonder.backend.dto.AuthResponse;
import com.yonder.backend.dto.LoginRequest;
import com.yonder.backend.dto.RegisterRequest;
import com.yonder.backend.services.Auth2Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//Almost the same as the regular controller, just slighly different for the testing of the spring data framework.
@RestController
@RequestMapping("/api/auth2")
@CrossOrigin(origins = "http://localhost:5173") //needed or it wont accept the front end.

public class Auth2Controller {
    private final Auth2Service auth2Service;

    public Auth2Controller(Auth2Service auth2Service) {
        this.auth2Service = auth2Service;
    }

    @PostMapping("/login2")//this endpoint will handle user login
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(auth2Service.login(request));

    }

    @PostMapping("/register2")//this endpoint will handle user registration
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(auth2Service.register(request));
    }

}
