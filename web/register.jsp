<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // If user is already logged in, redirect to dashboard.jsp
    HttpSession currentSession = request.getSession(false);
    if (currentSession != null && currentSession.getAttribute("username") != null) {
        response.sendRedirect("dashboard.jsp");
        return;
    }

    // Retrieve error message and previous inputs from RegisterServlet
    String errorMessage = (String) request.getAttribute("errorMessage");
    String usernameValue = (String) request.getAttribute("usernameValue");
    if (usernameValue == null) usernameValue = "";
    String emailValue = (String) request.getAttribute("emailValue");
    if (emailValue == null) emailValue = "";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>KJU Hostel - Register</title>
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
                <a href="register.jsp" class="nav-link nav-btn-login" style="margin-right: 8px;">Register</a>
                <a href="login.jsp" class="nav-link">Login</a>
            </div>
        </div>
    </nav>

    <!-- Main Content -->
    <main class="main-content">
        <div class="login-container">
            <!-- Navigation Tabs between Login and Register -->
            <div class="auth-tabs">
                <a href="login.jsp" class="auth-tab">Login</a>
                <a href="register.jsp" class="auth-tab active">Register</a>
            </div>

            <div class="login-header">
                <div class="login-icon">📝</div>
                <h2>Resident Registration</h2>
                <p>Create an account to access hostel services</p>
            </div>

            <!-- JavaScript Client-Side Validation Error Box (Phase 3) -->
            <div id="registerErrorBox" class="alert alert-error" style="display: none; margin-bottom: 16px;"></div>

            <!-- Server-Side Error Message (Phase 4: RegisterServlet & ValidationException) -->
            <% if (errorMessage != null && !errorMessage.isEmpty()) { %>
                <div class="alert alert-error">
                    <strong>✕ <%= errorMessage %></strong>
                </div>
            <% } %>

            <!-- Registration Form (POST to RegisterServlet) -->
            <form action="register" method="POST" id="registerForm">
                <div class="form-group">
                    <label for="regUsername" class="form-label">Username</label>
                    <input 
                        type="text" 
                        id="regUsername" 
                        name="username" 
                        class="form-control" 
                        placeholder="Enter username"
                        value="<%= usernameValue %>"
                        autocomplete="off"
                    >
                </div>

                <div class="form-group">
                    <label for="regEmail" class="form-label">Email</label>
                    <input 
                        type="email" 
                        id="regEmail" 
                        name="email" 
                        class="form-control" 
                        placeholder="Enter email address (e.g. student@kju.edu)"
                        value="<%= emailValue %>"
                        autocomplete="off"
                    >
                </div>

                <div class="form-group">
                    <label for="regPassword" class="form-label">Password</label>
                    <input 
                        type="password" 
                        id="regPassword" 
                        name="password" 
                        class="form-control" 
                        placeholder="Enter password (minimum 6 characters)"
                        autocomplete="off"
                    >
                </div>

                <div class="form-group">
                    <label for="regConfirmPassword" class="form-label">Confirm Password</label>
                    <input 
                        type="password" 
                        id="regConfirmPassword" 
                        name="confirmPassword" 
                        class="form-control" 
                        placeholder="Re-enter your password"
                        autocomplete="off"
                    >
                </div>

                <button type="submit" id="registerBtn" class="login-btn">Register</button>
            </form>

            <div class="auth-switch">
                Already have an account? <a href="login.jsp">Login here</a>
            </div>

            <div style="margin-top: 24px; text-align: center; font-size: 0.85rem; color: #64748b;">
                <p>Hostel Resident & Administration Portal</p>
                <p>For credentials or access issues, contact Warden Office.</p>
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
