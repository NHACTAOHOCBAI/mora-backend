package com.mora.backend.controller;

import com.mora.backend.model.dto.request.LoginRequest;
import com.mora.backend.model.dto.request.RegisterRequest;
import com.mora.backend.model.dto.response.ApiResponse;
import com.mora.backend.model.dto.response.AuthResponse;
import com.mora.backend.model.dto.response.UserResponse;
import com.mora.backend.service.UserService;
import com.mora.backend.service.VerificationDelivery;
import jakarta.validation.constraints.Email;
import com.mora.backend.service.GoogleSignIn;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final GoogleSignIn googleSignIn;
    private final VerificationDelivery verification;

    public record VerificationRequest(@NotBlank @Email @Size(max = 100) String email) {}

    @PostMapping("/resend-verification")
    public ResponseEntity<Void> resend(@Valid @RequestBody VerificationRequest request) {
        verification.enqueue(request.email());
        return ResponseEntity.accepted().build();
    }

    public record GoogleCredential(@NotBlank @Size(max = 8192) String credential) {}

    @PostMapping(value = "/google", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<AuthResponse> google(@Valid @RequestBody GoogleCredential request) {
        return ApiResponse.<AuthResponse>builder().result(googleSignIn.login(request.credential())).build();
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = userService.register(request);
        verification.enqueue(response.getEmail());
        return new ResponseEntity<>(
                ApiResponse.<UserResponse>builder()
                        .message("Đăng ký tài khoản thành công")
                        .result(response)
                        .build(),
                HttpStatus.CREATED
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(
                ApiResponse.<AuthResponse>builder()
                        .message("Đăng nhập thành công")
                        .result(response)
                        .build()
        );
    }
}
