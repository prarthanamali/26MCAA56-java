package servlet;

import model.User;
import service.UserService;
import service.UserServiceImpl;
import exception.ValidationException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * KJU HOSTEL MANAGEMENT SYSTEM - PHASE 4
 * 
 * Package: servlet
 * Class: RegisterServlet
 * Purpose: Handles user registration via GET (display form) and POST (process registration).
 *          Validates input on the server side using the existing UserService.
 */
public class RegisterServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        this.userService = new UserServiceImpl();
    }

    /**
     * Handles GET requests:
     * - Forwards to the registration JSP page (register.jsp)
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }

    /**
     * Handles POST requests:
     * - Extracts registration form fields (username, email, password, confirmPassword)
     * - Validates and registers the user on the server side
     * - On success: Forwards to login.jsp with success notification
     * - On failure: Forwards back to register.jsp with error message
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1: Read input fields from registration form
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Step 2: Create new User object
        User newUser = new User(username, email, password);

        try {
            // Step 3: Register user through UserService (server-side validation)
            userService.registerUser(newUser, confirmPassword);

            System.out.println("[KJU Hostel - Phase 4] New resident registered: " + username);
            System.out.println("[KJU Hostel - Phase 4] User JSON:\n" + newUser.toJson());

            // Step 4: Registration successful - Forward to login.jsp with a welcome message
            request.setAttribute("successMessage", 
                    "Registration successful! Account created for '" + username.trim() + "'. You can now login.");
            request.getRequestDispatcher("login.jsp").forward(request, response);

        } catch (ValidationException e) {
            // Step 5: Registration failed - Return to register.jsp with error and previous values
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("usernameValue", username != null ? username : "");
            request.setAttribute("emailValue", email != null ? email : "");

            System.out.println("[KJU Hostel - Phase 4] Registration validation failed: " + e.getMessage());

            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }
}
