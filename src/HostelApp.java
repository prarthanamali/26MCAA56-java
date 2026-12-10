import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// Phase 2 Package Imports
import model.User;
import service.UserService;
import service.UserServiceImpl;
import exception.ValidationException;

/**
 * KJU HOSTEL MANAGEMENT SYSTEM - PHASE 1
 * 
 * Class: HostelApp
 * Purpose: Simple Java Web Application Server
 * 
 * Beginner-friendly code:
 * - Uses standard built-in Java HttpServer (no external libraries needed)
 * - Connects HTML frontend with Java User class
 * - Performs Phase 1 login validation
 */
public class HostelApp {

    // Port number for the web application
    // Default Port number for the web application
    private static int port = 8080;

    // Track the currently logged in user (in-memory for Phase 1)
    private static String loggedInUser = null;

    public static void main(String[] args) {
        HttpServer server = null;
        try {
            // Attempt to create HTTP Server on default port 8080
            server = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (java.net.BindException e) {
            // If port 8080 is occupied, try 8081 automatically
            System.out.println("[INFO] Port 8080 is already in use. Trying port 8081...");
            try {
                port = 8081;
                server = HttpServer.create(new InetSocketAddress(port), 0);
            } catch (IOException ex) {
                System.err.println("[ERROR] Could not start server: " + ex.getMessage());
                return;
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Error starting server: " + e.getMessage());
            return;
        }

        try {
            // Register routes for the Hostel System
            server.createContext("/", new PageHandler("index.html"));
            server.createContext("/home", new PageHandler("index.html"));
            server.createContext("/students", new PageHandler("students.html"));
            server.createContext("/rooms", new PageHandler("rooms.html"));
            server.createContext("/complaints", new PageHandler("complaints.html"));
            server.createContext("/notices", new PageHandler("notices.html"));
            server.createContext("/about", new PageHandler("about.html"));
            server.createContext("/login", new LoginHandler());
            server.createContext("/register", new RegisterHandler());
            server.createContext("/logout", new LogoutHandler());
            server.createContext("/api/user", new UserJsonHandler());
            server.createContext("/css/style.css", new StaticFileHandler("css/style.css", "text/css"));
            server.createContext("/js/validation.js",
                    new StaticFileHandler("js/validation.js", "application/javascript"));

            // Start the server
            server.setExecutor(null); // default executor
            server.start();

            System.out.println("==================================================");
            System.out.println("   KJU HOSTEL MAINTENANCE & MANAGEMENT SYSTEM     ");
            System.out.println("==================================================");
            System.out.println(" Server is running successfully!");
            System.out.println(" Open your web browser and visit:");
            System.out.println(" http://localhost:" + port);
            System.out.println("==================================================");

        } catch (Exception e) {
            System.err.println("[ERROR] Error configuring server: " + e.getMessage());
        }
    }

    /**
     * Handler for standard web pages (Home, Students, Rooms, Complaints, Notices,
     * About)
     */
    static class PageHandler implements HttpHandler {
        private final String htmlFileName;

        public PageHandler(String htmlFileName) {
            this.htmlFileName = htmlFileName;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();

            // Redirect root to index.html if needed
            if (path.equals("/") || path.equals("/home") || path.endsWith(".html") || !path.contains(".")) {
                String htmlContent = readWebFile(htmlFileName);

                if (htmlContent == null) {
                    sendResponse(exchange, 404, "Page not found: " + htmlFileName, "text/plain");
                    return;
                }

                // Inject user navigation status (Login vs Logged in)
                htmlContent = injectNavUser(htmlContent);

                sendResponse(exchange, 200, htmlContent, "text/html; charset=UTF-8");
            } else {
                sendResponse(exchange, 404, "Not Found", "text/plain");
            }
        }
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method)) {

                String htmlContent = readWebFile("login.html");
                if (htmlContent == null) {
                    sendResponse(exchange, 404, "Login page not found", "text/plain");
                    return;
                }

                String query = exchange.getRequestURI().getQuery();
                String messageHtml = "";
                if (query != null && query.contains("logout=true")) {
                    messageHtml = "<div class='alert alert-info'>You have been logged out successfully.</div>";
                }

                if (loggedInUser != null) {
                    messageHtml = "<div class='alert alert-success'>Currently logged in as <strong>"
                            + escapeHtml(loggedInUser) + "</strong>.</div>";
                }

                htmlContent = htmlContent.replace("{{MESSAGE_BLOCK}}", messageHtml);
                htmlContent = htmlContent.replace("{{USERNAME_VALUE}}", "");
                htmlContent = injectNavUser(htmlContent);

                sendResponse(exchange, 200, htmlContent, "text/html; charset=UTF-8");

            } else if ("POST".equalsIgnoreCase(method)) {

                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                String username = getFormParam(body, "username");
                String password = getFormParam(body, "password");

                User user = new User(username, password);

                UserService userService = new UserServiceImpl();

                String messageHtml;
                try {

                    userService.authenticate(user);

                    loggedInUser = user.getUsername().trim();

                    User registeredUser = userService.findUserByUsername(loggedInUser);
                    if (registeredUser != null) {
                        System.out.println("[KJU Hostel] Login successful for: " + loggedInUser);
                        System.out.println("[KJU Hostel] Resident JSON Representation:\n" + registeredUser.toJson());
                    } else {
                        System.out.println("[KJU Hostel] Login successful for: " + loggedInUser);
                    }

                    messageHtml = "<div class='alert alert-success'>"
                            + "<strong>✓ Login successful!</strong> Welcome, " + escapeHtml(loggedInUser) + "."
                            + "<div style='margin-top: 10px;'>"
                            + "<a href='/' class='btn btn-primary btn-sm'>Go to Dashboard &rarr;</a>"
                            + "</div>"
                            + "</div>";

                } catch (ValidationException e) {

                    messageHtml = "<div class='alert alert-error'>"
                            + "<strong>✕ " + escapeHtml(e.getMessage()) + "</strong>"
                            + "</div>";
                }

                String htmlContent = readWebFile("login.html");
                htmlContent = htmlContent.replace("{{MESSAGE_BLOCK}}", messageHtml);
                htmlContent = htmlContent.replace("{{USERNAME_VALUE}}", escapeHtml(username));
                htmlContent = injectNavUser(htmlContent);

                sendResponse(exchange, 200, htmlContent, "text/html; charset=UTF-8");
            } else {
                sendResponse(exchange, 405, "Method Not Allowed", "text/plain");
            }
        }
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method)) {
                String htmlContent = readWebFile("register.html");
                if (htmlContent == null) {
                    sendResponse(exchange, 404, "Register page not found", "text/plain");
                    return;
                }

                String messageHtml = "";
                if (loggedInUser != null) {
                    messageHtml = "<div class='alert alert-info'>Currently logged in as <strong>"
                            + escapeHtml(loggedInUser) + "</strong>.</div>";
                }

                htmlContent = htmlContent.replace("{{MESSAGE_BLOCK}}", messageHtml);
                htmlContent = htmlContent.replace("{{USERNAME_VALUE}}", "");
                htmlContent = htmlContent.replace("{{EMAIL_VALUE}}", "");
                htmlContent = injectNavUser(htmlContent);

                sendResponse(exchange, 200, htmlContent, "text/html; charset=UTF-8");

            } else if ("POST".equalsIgnoreCase(method)) {
                // Read POST form data
                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                // Extract registration form fields
                String username = getFormParam(body, "username");
                String email = getFormParam(body, "email");
                String password = getFormParam(body, "password");
                String confirmPassword = getFormParam(body, "confirmPassword");

                User newUser = new User(username, email, password);
                UserService userService = new UserServiceImpl();

                String messageHtml;
                boolean isSuccess = false;

                try {
                    // Register user using service interface
                    userService.registerUser(newUser, confirmPassword);
                    isSuccess = true;

                    // Phase 3: Represent registered user data as JSON (logged on server, password
                    // omitted)
                    System.out.println("[KJU Hostel] Resident registered successfully!");
                    System.out.println("[KJU Hostel] User JSON Representation:\n" + newUser.toJson());

                    messageHtml = "<div class='alert alert-success'>"
                            + "<strong>✓ Registration successful!</strong> Account created for <strong>"
                            + escapeHtml(newUser.getUsername()) + "</strong>.<br>"
                            + "Your resident profile is active for this session."
                            + "<div style='margin-top: 10px;'>"
                            + "<a href='/login' class='btn btn-primary btn-sm'>Proceed to Login &rarr;</a>"
                            + "</div>"
                            + "</div>";

                } catch (ValidationException e) {
                    // Display friendly validation error message from backend
                    messageHtml = "<div class='alert alert-error'>"
                            + "<strong>✕ " + escapeHtml(e.getMessage()) + "</strong>"
                            + "</div>";
                }

                String htmlContent = readWebFile("register.html");
                htmlContent = htmlContent.replace("{{MESSAGE_BLOCK}}", messageHtml);
                htmlContent = htmlContent.replace("{{USERNAME_VALUE}}", isSuccess ? "" : escapeHtml(username));
                htmlContent = htmlContent.replace("{{EMAIL_VALUE}}", isSuccess ? "" : escapeHtml(email));
                htmlContent = injectNavUser(htmlContent);

                sendResponse(exchange, 200, htmlContent, "text/html; charset=UTF-8");
            } else {
                sendResponse(exchange, 405, "Method Not Allowed", "text/plain");
            }
        }
    }

    /**
     * Handler for JSON User Data Endpoint (Phase 3: returns user data in JSON
     * format)
     */
    static class UserJsonHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            UserService userService = new UserServiceImpl();
            if (loggedInUser != null && !loggedInUser.isEmpty()) {
                User user = userService.findUserByUsername(loggedInUser);
                if (user == null) {
                    user = new User(loggedInUser, loggedInUser + "@kju.edu", "");
                }
                // Return clean JSON representation (passwords are omitted)
                sendResponse(exchange, 200, user.toJson(), "application/json; charset=UTF-8");
            } else {
                String guestJson = "{\n  \"status\": \"guest\",\n  \"message\": \"No resident currently logged in\"\n}";
                sendResponse(exchange, 200, guestJson, "application/json; charset=UTF-8");
            }
        }
    }

    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            loggedInUser = null;
            // Redirect to login page
            exchange.getResponseHeaders().set("Location", "/login?logout=true");
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        }
    }

    static class StaticFileHandler implements HttpHandler {
        private final String relativePath;
        private final String contentType;

        public StaticFileHandler(String relativePath, String contentType) {
            this.relativePath = relativePath;
            this.contentType = contentType;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String content = readWebFile(relativePath);
            if (content != null) {
                sendResponse(exchange, 200, content, contentType);
            } else {
                sendResponse(exchange, 404, "File Not Found: " + relativePath, "text/plain");
            }
        }
    }

    private static String readWebFile(String fileName) {
        File[] candidates = new File[] {
                new File("web", fileName),
                new File("../web", fileName),
                new File(System.getProperty("user.dir"), "web/" + fileName),
                new File("c:/kju hostel maintaiance/web", fileName),
                new File("c:\\kju hostel maintaiance\\web", fileName)
        };

        for (File f : candidates) {
            if (f.exists() && f.isFile()) {
                try {
                    return Files.readString(f.toPath(), StandardCharsets.UTF_8);
                } catch (IOException e) {
                    // Try next candidate
                }
            }
        }
        System.err.println("Could not find file: " + fileName);
        return null;
    }

    private static String injectNavUser(String html) {
        if (html == null)
            return "";
        if (loggedInUser != null && !loggedInUser.isEmpty()) {
            String loggedInNav = "<span class='nav-user'>👤 " + escapeHtml(loggedInUser) + "</span> "
                    + "<a href='/logout' class='nav-link nav-btn-logout'>Logout</a>";
            return html.replace("{{NAV_USER_LINK}}", loggedInNav);
        } else {
            String loginNav = "<a href='/register' class='nav-link' style='margin-right: 8px;'>Register</a>"
                    + "<a href='/login' class='nav-link nav-btn-login'>Login</a>";
            return html.replace("{{NAV_USER_LINK}}", loginNav);
        }
    }

    private static String getFormParam(String formData, String paramName) {
        if (formData == null || formData.isEmpty()) {
            return "";
        }
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length >= 1) {
                String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
                if (key.equals(paramName)) {
                    if (keyValue.length == 2) {
                        return URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);
                    } else {
                        return "";
                    }
                }
            }
        }
        return "";
    }

    /**
     * Helper: Escape HTML special characters for safety
     */
    private static String escapeHtml(String input) {
        if (input == null)
            return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /**
     * Helper: Send HTTP response back to the client
     */
    private static void sendResponse(HttpExchange exchange, int statusCode, String responseText, String contentType)
            throws IOException {
        byte[] bytes = responseText.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
