package com.eduportal.userservice.controller;

import com.eduportal.userservice.dto.AuthResponse;
import com.eduportal.userservice.dto.LoginRequest;
import com.eduportal.userservice.dto.RegisterRequest;
import com.eduportal.userservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * TEACHING: Controller layer rules:
 * 1. THIN controllers - no business logic here, only HTTP handling
 * 2. Read request → call service → return response
 * 3. @Valid triggers Bean Validation (throws MethodArgumentNotValidException if fails)
 * 4. Return ResponseEntity<T> to control HTTP status code explicitly
 *
 * @RestController = @Controller + @ResponseBody
 * Every method's return value is serialized to JSON automatically (via Jackson).
 *
 * @RequestMapping("/api/auth") = base path for all methods in this controller
 * Combined with method-level @PostMapping:
 *   POST /api/auth/register
 *   POST /api/auth/login
 *
 * HTTP Status codes to know:
 * 200 OK          - successful read
 * 201 CREATED     - successful resource creation
 * 204 NO CONTENT  - successful with no response body (delete)
 * 400 BAD REQUEST - invalid input
 * 401 UNAUTHORIZED - not authenticated
 * 403 FORBIDDEN   - authenticated but not authorized
 * 404 NOT FOUND   - resource doesn't exist
 * 409 CONFLICT    - duplicate resource
 * 500 INTERNAL SERVER ERROR - unexpected server error
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
