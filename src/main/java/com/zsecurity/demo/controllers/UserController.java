package com.zsecurity.demo.controllers;

import com.zsecurity.demo.entity.*;
import com.zsecurity.demo.exceptions.IncorrectOldPasswordException;
import com.zsecurity.demo.exceptions.UserAlreadyExistsWithEmail;
import com.zsecurity.demo.services.TempTokenService;
import com.zsecurity.demo.services.ImageServices;
import com.zsecurity.demo.services.Services;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class UserController {

    @Autowired
    private Services services;

    @Autowired
    private ImageServices imageServices;

    @Autowired
    private TempTokenService tempTokenService;

    // ─────────────────────────────────────────────
    //  AUTH ENDPOINTS
    // ─────────────────────────────────────────────

    /**
     * Register a new user.
     * POST /reg
     */
    @PostMapping("/reg")
    public ResponseEntity<Users> register(@Valid @RequestBody Users users)
            throws UserAlreadyExistsWithEmail {
        Users registered = services.register(users);
        return ResponseEntity.status(HttpStatus.CREATED).body(registered);
    }

    /**
     * Login with email and password.
     * POST /login
     */
    @PostMapping("/login")
    public ResponseEntity<String> logIn(
            @Valid @RequestBody Users users,
            HttpServletResponse response) {
        return ResponseEntity.ok(services.logIn(users, response));
    }

    /**
     * Refresh the JWT access token using the refresh token cookie.
     * POST /refresh-token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<String> refreshToken(
            HttpServletRequest request,
            HttpServletResponse response) {
        return ResponseEntity.ok(services.refreshToken(request, response));
    }

    /**
     * Logout and clear auth cookies.
     * POST /logoutt
     */
    @PostMapping("/logoutt")
    public ResponseEntity<String> logout(
            HttpServletRequest request,
            HttpServletResponse response) {
        return ResponseEntity.ok(services.logOutcont(request, response));
    }

    /**
     * Verify one-time OAuth2 temp token issued after OAuth2 login.
     * POST /verify-temptoken
     */
    @PostMapping("/verify-temptoken")
    public ResponseEntity<Boolean> verifyTempToken(@RequestParam("token") String token) {
        boolean valid = tempTokenService.verifyAndDeleteToken(token);
        if (!valid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(false);
        }
        return ResponseEntity.ok(true);
    }

    // ─────────────────────────────────────────────
    //  PASSWORD ENDPOINTS
    // ─────────────────────────────────────────────

    /**
     * Send OTP to email for password reset.
     * POST /forget-password
     */
    @PostMapping("/forget-password")
    public ResponseEntity<String> forgetPassword(@Valid @RequestBody AppRequest appRequest) {
        return ResponseEntity.ok(services.forgetPassword(appRequest));
    }

    /**
     * Reset password using OTP.
     * POST /reset-password
     */
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetOtp resetOtp)
            throws Exception {
        return ResponseEntity.ok(services.ResetPassword(resetOtp));
    }

    /**
     * Change password for logged-in user.
     * POST /change-password
     */
    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @RequestBody ChangePassword changePassword)
            throws IncorrectOldPasswordException {
        return ResponseEntity.ok(services.changePasswords(changePassword));
    }

    // ─────────────────────────────────────────────
    //  USER PROFILE ENDPOINTS
    // ─────────────────────────────────────────────

    /**
     * Get current authenticated user's profile.
     * GET /me
     */
    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser(@AuthenticationPrincipal Users user) {
        UserDTO userDTO = UserDTO.builder()
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .imageURL(user.getImageLink())
                .gender(user.getGender())
                .dob(user.getDob())
                .roles(user.getRoles().name())
                .build();
        return ResponseEntity.ok(userDTO);
    }

    /**
     * Update profile fields (firstName, lastName, dob, gender).
     * POST /update-profile
     */
    @PostMapping("/update-profile")
    public ResponseEntity<String> updateProfile(@RequestBody UserDTO userDTO) {
        Users user = (Users) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
        services.updateProfile(userDTO, user.getEmail());
        return ResponseEntity.ok("Profile updated successfully");
    }

    // ─────────────────────────────────────────────
    //  IMAGE ENDPOINTS
    // ─────────────────────────────────────────────

    /**
     * Upload a new profile image.
     * POST /upload
     */
    @PostMapping("/upload")
    public ResponseEntity<String> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name) throws IOException {
        String url = imageServices.getImageUrl(file, name);
        return ResponseEntity.status(HttpStatus.CREATED).body(url);
    }

    /**
     * Change an existing profile image.
     * POST /change
     */
    @PostMapping("/change")
    public ResponseEntity<String> changeImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name) throws IOException {
        String url = imageServices.changeImg(file, name);
        return ResponseEntity.ok(url);
    }

    /**
     * Remove profile image.
     * POST /remove
     */
    @PostMapping("/remove")
    public ResponseEntity<String> removeImage(@RequestParam("name") String name)
            throws IOException {
        imageServices.removeImage(name);
        return ResponseEntity.ok("Image removed successfully");
    }

    // ─────────────────────────────────────────────
    //  ADMIN ENDPOINTS
    // ─────────────────────────────────────────────

    /**
     * Get all users (Admin only).
     * GET /api/admin/users
     */
    @GetMapping("/api/admin/users")
    public ResponseEntity<List<Users>> getAllUsers() {
        return ResponseEntity.ok(services.getAllUSer());
    }

    /**
     * Get user analytics overview (Admin only).
     * GET /api/admin/analytics/overview
     */
    @GetMapping("/api/admin/analytics/overview")
    public ResponseEntity<GetAllUserOverview> getUserOverview() {
        return ResponseEntity.ok(services.getAllUserOverview());
    }

    /**
     * Deactivate a user by ID (Admin only).
     * PUT /api/admin/users/{id}/deactivate
     */
    @PutMapping("/api/admin/users/{id}/deactivate")
    public ResponseEntity<String> deactivateUser(@PathVariable long id) {
        services.deactivateUSer(id);
        return ResponseEntity.ok("User deactivated successfully");
    }

    /**
     * Delete a user by ID (Admin only).
     * DELETE /api/admin/users/{id}
     */
    @DeleteMapping("/api/admin/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable long id) {
        services.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    /**
     * Get a single user by ID.
     * GET /api/user/{id}
     */
    @GetMapping("/api/user/{id}")
    public ResponseEntity<Users> getUserById(@PathVariable long id) {
        return ResponseEntity.ok(services.getUserByID(id));
    }
}