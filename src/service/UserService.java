package service;

import model.User;
import exception.ValidationException;

/**
 * KJU HOSTEL MANAGEMENT SYSTEM - PHASE 2 & 3
 * 
 * Package: service
 * Interface: UserService
 * Purpose: Declares operations for user validation, authentication, and registration
 * 
 * Concepts demonstrated:
 * 1. Interface definition
 * 2. Method signature with checked exception (throws ValidationException)
 * 3. Contract extension for Phase 3 user registration
 */
public interface UserService {

    /**
     * Validates user inputs (empty checks and length checks).
     * Throws ValidationException if input is invalid.
     */
    void validateUser(User user) throws ValidationException;

    /**
     * Authenticates a user login attempt.
     */
    boolean authenticate(User user) throws ValidationException;

    /**
     * Phase 3: Registers a new user with email and confirm password verification.
     */
    void registerUser(User user, String confirmPassword) throws ValidationException;

    /**
     * Phase 3: Finds an existing user by username.
     */
    User findUserByUsername(String username);
}

