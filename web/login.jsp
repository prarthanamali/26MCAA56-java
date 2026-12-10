<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // If user is already logged in, redirect straight to dashboard.jsp
    HttpSession currentSession = request.getSession(false);
    if (currentSession != null && currentSession.getAttribute("username") != null) {
        response.sendRedirect("dashboard.jsp");
        return;
    }

    // Retrieve any messages passed from LoginServlet or RegisterServlet
    String errorMessage = (String) request.getAttribute("errorMessage");
    String successMessage = (String) request.getAttribute("successMessage");
    String usernameValue = (String) request.getAttribute("usernameValue");
    if (usernameValue == null) {
        usernameValue = "";
    }
    String logoutParam = request.getParameter("logout");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>KJU Hostel - Login</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

    <!-- Top Header -->
    <header class="top-header">
        <div class="header-container">
            <a href="index.html" class="brand">
                <span class="brand-icon">🏨</span>
                <div class="brand-text">
                    <h1>KJU HOSTEL</h1>
                    <p>Hostel Maintenance and Management System</p>
                </div>
            </a>
        </div>
    </header>

    <!-- Navigation Bar -->
    <nav class="navbar">
        <div class="nav-container">
            <ul class="nav-links">
                <li class="nav-item"><a href="index.html" class="nav-link">Home</a></li>
                <li class="nav-item"><a href="students.html" class="nav-link">Students</a></li>
                <li class="nav-item"><a href="rooms.html" class="nav-link">Rooms</a></li>
                <li class="nav-item"><a href="complaints.html" class="nav-link">Complaints</a></li>
                <li class="nav-item"><a href="notices.html" class="nav-link">Notices</a></li>
                <li class="nav-item"><a href="about.html" class="nav-link">About</a></li>
            </ul>
            <div class="nav-user-area">
                <a href="register.jsp" class="nav-link" style="margin-right: 8px;">Register</a>
                <a href="login.jsp" class="nav-link nav-btn-login">Login</a>
            </div>
        </div>
    </nav>

    <!-- Main Content -->
    <main class="main-content">
        <div class="login-container">
            <!-- Navigation Tabs between Login and Register -->
            <div class="auth-tabs">
                <a href="login.jsp" class="auth-tab active">Login</a>
                <a href="register.jsp" class="auth-tab">Register</a>
            </div>

            <div class="login-header">
                <div class="login-icon">🔐</div>
                <h2>Resident Login</h2>
                <p>Sign in to access your hostel account</p>
            </div>

            <!-- JavaScript Client-Side Validation Error Box (Phase 3) -->
            <div id="loginErrorBox" class="alert alert-error" style="display: none; margin-bottom: 16px;"></div>

            <!-- Server-Side Messages (Phase 4: Servlets and Validation) -->
            <% if (errorMessage != null && !errorMessage.isEmpty()) { %>
                <div class="alert alert-error">
                    <strong>✕ <%= errorMessage %></strong>
                </div>
            <% } else if (successMessage != null && !successMessage.isEmpty()) { %>
                <div class="alert alert-success">
                    <strong>✓ <%= successMessage %></strong>
                </div>
            <% } else if ("true".equals(logoutParam)) { %>
                <div class="alert alert-info">
                    You have been logged out successfully. Active session was invalidated.
                </div>
            <% } %>

            <!-- Login Form (POST to LoginServlet) -->
            <form action="login" method="POST" id="loginForm">
                <div class="form-group">
                    <label for="username" class="form-label">Username</label>
                    <input 
                        type="text" 
                        id="username" 
                        name="username" 
                        class="form-control" 
                        placeholder="Enter your username"
                        value="<%= usernameValue %>"
                        autocomplete="off"
                    >
                </div>

                <div class="form-group">
                    <label for="password" class="form-label">Password</label>
                    <input 
                        type="password" 
                        id="password" 
                        name="password" 
                        class="form-control" 
                        placeholder="Enter your password"
                        autocomplete="off"
                    >
                </div>

                <button type="submit" id="loginBtn" class="login-btn">Login</button>
            </form>

            <div class="auth-switch">
                Don't have an account? <a href="register.jsp">Register here</a>
            </div>

            <div style="margin-top: 24px; text-align: center; font-size: 0.85rem; color: #64748b;">
                <p>Hostel Resident & Administration Portal</p>
                <p>Default test accounts: <code>student01</code> / <code>password123</code> or <code>rahul</code> / <code>1234</code></p>
            </div>
        </div>
    </main>

    <!-- Footer -->
    <footer class="footer">
        <div class="footer-container">
            <p>&copy; 2026 KJU Hostel Management System. All rights reserved.</p>
            <p>KJU Campus, Hostel Administration Office | Contact: hostel-help@kju.edu</p>
        </div>
    </footer>

    <!-- Simple JavaScript Form Validation (Phase 3 preserved) -->
    <script src="js/validation.js"></script>

</body>
</html>
