package service;

import model.User;
import exception.ValidationException;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * KJU HOSTEL MANAGEMENT SYSTEM - PHASE 2 & 3
 * 
 * Package: service
 * Class: UserServiceImpl
 * Purpose: Implements UserService interface to perform user input validation,
 *          authentication, and Phase 3 session-based registration.
 * 
 * Concepts demonstrated:
 * 1. Interface implementation (implements UserService)
 * 2. Basic String validation (isEmpty, length, format checks)
 * 3. Throwing custom exceptions (throw new ValidationException(...))
 * 4. Phase 3: Simple in-memory user registry for the running session
 * 5. Persistence: Saves user records to physical JSON files (data/users.json)
 */
public class UserServiceImpl implements UserService {

    // Minimum character length requirements
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MIN_PASSWORD_LENGTH = 4;
    private static final int MIN_REG_PASSWORD_LENGTH = 6;

    // In-memory store for registered users during this application session
    // (Simple and transparent: does not require a database for this phase)
    private static final Map<String, User> registeredUsers = new HashMap<>();

    static {
        // Pre-loaded default hostel users for testing and demonstration
        registeredUsers.put("student01", new User("student01", "student01@kju.edu", "password123"));
        registeredUsers.put("rahul", new User("rahul", "rahul@kju.edu", "1234"));
        saveUsersToJsonFile();
    }

    /**
     * Phase 2: Validates username and password inputs for login.
     * Throws ValidationException with user-friendly message on failure.
     */
    @Override
    public void validateUser(User user) throws ValidationException {
        // Step 0: Ensure user object exists
        if (user == null) {
            throw new ValidationException("User information is missing.");
        }

        String username = user.getUsername();
        String password = user.getPassword();

        // Step 1: Check empty username
        if (username == null || username.trim().isEmpty() || username.trim().length() == 0) {
            throw new ValidationException("Please enter username.");
        }

        // Step 2: Check username minimum length
        if (username.trim().length() < MIN_USERNAME_LENGTH) {
            throw new ValidationException("Username must be at least " + MIN_USERNAME_LENGTH + " characters long.");
        }

        // Step 3: Check empty password
        if (password == null || password.trim().isEmpty() || password.trim().length() == 0) {
            throw new ValidationException("Please enter password.");
        }

        // Step 4: Check password minimum length
        if (password.trim().length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
        }
    }

    /**
     * Phase 2 & 3: Authenticates user by performing validation and checking credentials
     */
    @Override
    public boolean authenticate(User user) throws ValidationException {
        // Step 1: Base validation of user inputs
        validateUser(user);

        // Step 2: Check against in-memory registered users if exists
        String usernameKey = user.getUsername().trim().toLowerCase();
        if (registeredUsers.containsKey(usernameKey)) {
            User registered = registeredUsers.get(usernameKey);
            if (!registered.getPassword().equals(user.getPassword())) {
                throw new ValidationException("Invalid password. Please check your credentials.");
            }
        }
        return true;
    }

    /**
     * Phase 3: Registers a new user.
     * Validates username, email, password, and confirm password matching.
     */
    @Override
    public void registerUser(User user, String confirmPassword) throws ValidationException {
        if (user == null) {
            throw new ValidationException("Registration details are missing.");
        }

        String username = user.getUsername();
        String email = user.getEmail();
        String password = user.getPassword();

        // 1. Check empty username
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Please enter a username.");
        }

        // 2. Check username length
        if (username.trim().length() < MIN_USERNAME_LENGTH) {
            throw new ValidationException("Username must be at least " + MIN_USERNAME_LENGTH + " characters long.");
        }

        // 3. Check empty email
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Please enter an email address.");
        }

        // 4. Basic email format check
        String trimmedEmail = email.trim();
        int atIndex = trimmedEmail.indexOf('@');
        int dotIndex = trimmedEmail.lastIndexOf('.');
        if (atIndex < 1 || dotIndex <= atIndex + 1 || dotIndex >= trimmedEmail.length() - 1) {
            throw new ValidationException("Please enter a valid email address (e.g., student@kju.edu).");
        }

        // 5. Check empty password
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Please enter a password.");
        }

        // 6. Check password minimum length for registration
        if (password.length() < MIN_REG_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at least " + MIN_REG_PASSWORD_LENGTH + " characters long.");
        }

        // 7. Check confirm password match
        if (confirmPassword == null || !password.equals(confirmPassword)) {
            throw new ValidationException("Confirm password does not match the password.");
        }

        // 8. Check if username already exists in in-memory session
        String usernameKey = username.trim().toLowerCase();
        if (registeredUsers.containsKey(usernameKey)) {
            throw new ValidationException("Username '" + username + "' is already registered. Please login or choose another.");
        }

        // Save in-memory for the current application session
        registeredUsers.put(usernameKey, user);

        // Also persist to physical users.json file on disk
        saveUsersToJsonFile();
    }

    /**
     * Persists registered users to physical JSON files:
     * 1. data/users.json (project folder)
     * 2. web/data/users.json (accessible via web server)
     */
    public static synchronized void saveUsersToJsonFile() {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("[\n");
            int i = 0;
            int total = registeredUsers.size();
            for (User u : registeredUsers.values()) {
                i++;
                sb.append("  {\n");
                sb.append("    \"username\": \"").append(u.getUsername() != null ? u.getUsername() : "").append("\",\n");
                sb.append("    \"email\": \"").append(u.getEmail() != null ? u.getEmail() : "").append("\",\n");
                sb.append("    \"password\": \"").append(u.getPassword() != null ? u.getPassword() : "").append("\"\n");
                sb.append("  }").append(i < total ? ",\n" : "\n");
            }
            sb.append("]\n");

            String json = sb.toString();

            // 1. Save to data/users.json
            File dataDir = new File("data");
            if (!dataDir.exists()) dataDir.mkdirs();
            Files.writeString(Path.of("data", "users.json"), json, StandardCharsets.UTF_8);

            // 2. Save to web/data/users.json
            File webDataDir = new File("web/data");
            if (!webDataDir.exists()) webDataDir.mkdirs();
            Files.writeString(Path.of("web", "data", "users.json"), json, StandardCharsets.UTF_8);

            // 3. Save to Tomcat ROOT/data/users.json if deployed
            File rootDataDir = new File("apache-tomcat-10.1.61/webapps/ROOT/data");
            if (rootDataDir.exists()) {
                Files.writeString(Path.of("apache-tomcat-10.1.61", "webapps", "ROOT", "data", "users.json"), json, StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            System.err.println("[NOTE] Could not write to users.json: " + e.getMessage());
        }
    }

    /**
     * Phase 3: Find user by username from in-memory session registry
     */
    @Override
    public User findUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        return registeredUsers.get(username.trim().toLowerCase());
    }
}

