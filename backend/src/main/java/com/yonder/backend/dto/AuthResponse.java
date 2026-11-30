package com.yonder.backend.dto;

/**
 * Class name: AuthResponse
 * Date: 10/21/2026
 * Modified: 11/29/2026
 * Programmer: Christian Bartle
 *
 * Description: Data transfer object (DTO) containing the result information
 * returned by the backend after a successful login or registration. Once the
 * Authservice.java has processed the login or registration request, it creates an
 * AuthResponse object with a message and the user's ID. This object is 
 * converted to a JSON response prior to sending it to the front end.
 *
 * Important functions:
 * - AuthResponse(String, Long) creates a response containing
 *   a message, the user's ID.
 * - getMessage(), getUserId()  return those values.
 *
 * Data structures:
 *  - String message, Long userId.
 *
 *
 * Note, this folder(DTO) which this file is under is simply used to store java
 * classes that create objects that convert JSON data to objects for the
 * java backend (Requests), and then convert objects to JSON data to send back to
 * the front end(Responses). hence, the name, DTO for Data Transfer Object.
 * It is NOT used to store data in the database, that is what the models folder is for.
 */

public class AuthResponse {
    private String message;
    private Long userId;
    private String accessToken;

    public AuthResponse(String message, Long userId, String accessToken) {
        this.message = message;
        this.userId = userId;
        this.accessToken = accessToken;
    }

    public String getMessage() {
        return message;
    }

    public Long getUserId() {
        return userId;
    }

    public String getAccessToken(){
        return accessToken;
    }
}
