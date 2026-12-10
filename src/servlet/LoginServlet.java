package servlet;

import model.User;
import service.UserService;
import service.UserServiceImpl;
import exception.ValidationException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class LoginServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        // Initialize the user service implementation
        this.userService = new UserServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("username") != null) {
            response.sendRedirect("dashboard.jsp");
            return;
        }

        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        User user = new User(username, password);

        try {

            userService.authenticate(user);

            HttpSession session = request.getSession(true);
            String cleanUsername = username.trim();
            session.setAttribute("username", cleanUsername);

            User registeredUser = userService.findUserByUsername(cleanUsername);
            if (registeredUser != null && registeredUser.getEmail() != null) {
                session.setAttribute("email", registeredUser.getEmail());
            }

            System.out.println("[KJU Hostel - Phase 4] User logged in: " + cleanUsername + " (Session ID: "
                    + session.getId() + ")");

            response.sendRedirect("dashboard.jsp");

        } catch (ValidationException e) {

            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("usernameValue", username != null ? username : "");

            System.out.println("[KJU Hostel - Phase 4] Login failed for '" + username + "': " + e.getMessage());

            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}
