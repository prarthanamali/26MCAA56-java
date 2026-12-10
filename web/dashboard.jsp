<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // ========================================================
    // PHASE 4 REQUIREMENT 5: RESTRICT ACCESS WITHOUT LOGIN
    // ========================================================
    // Server-side check: Retrieve current session without creating a new one
    HttpSession userSession = request.getSession(false);
    if (userSession == null || userSession.getAttribute("username") == null) {
        // Not logged in -> Redirect immediately to login page
        response.sendRedirect("login.jsp");
        return;
    }

    // Retrieve the authenticated username from session
    String username = (String) userSession.getAttribute("username");
    String email = (String) userSession.getAttribute("email");
    if (email == null) {
        email = username + "@kju.edu";
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>KJU Hostel - Resident Dashboard</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

    <!-- Top Header -->
    <header class="top-header">
        <div class="header-container">
            <a href="dashboard.jsp" class="brand">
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
                <li class="nav-item"><a href="dashboard.jsp" class="nav-link active">Home</a></li>
                <li class="nav-item"><a href="students.html" class="nav-link">Students</a></li>
                <li class="nav-item"><a href="rooms.html" class="nav-link">Rooms</a></li>
                <li class="nav-item"><a href="complaints.html" class="nav-link">Complaints</a></li>
                <li class="nav-item"><a href="notices.html" class="nav-link">Notices</a></li>
                <li class="nav-item"><a href="about.html" class="nav-link">About</a></li>
            </ul>
            <div class="nav-user-area">
                <!-- User session status and LogoutServlet link -->
                <span class="nav-user">👤 <%= username %></span>
                <a href="logout" class="nav-link nav-btn-logout">Logout</a>
            </div>
        </div>
    </nav>

    <!-- Main Content -->
    <main class="main-content">
        <!-- Hero Welcome Banner with dynamic session username -->
        <section class="hero-banner">
            <div class="hero-text">
                <h2>Welcome, <%= username %>!</h2>
                <p>Welcome to your KJU Hostel Management dashboard. Monitor resident admissions, room allocations, facilities maintenance, and administrative announcements in one centralized system.</p>
                <p style="margin-top: 8px; font-size: 0.9rem; opacity: 0.9;">
                    Registered Email: <strong><%= email %></strong> | Session Status: <span style="color: #4ade80;">Active</span>
                </p>
            </div>
            <div class="hero-stats">
                <div class="hero-pill">
                    <span class="pill-number">120</span>
                    <span class="pill-label">Residents</span>
                </div>
                <div class="hero-pill">
                    <span class="pill-number">50</span>
                    <span class="pill-label">Total Rooms</span>
                </div>
                <div class="hero-pill">
                    <span class="pill-number">3</span>
                    <span class="pill-label">Pending Issues</span>
                </div>
            </div>
        </section>

        <!-- Module Overview Cards -->
        <div class="page-header">
            <div class="page-title">
                <h2>System Overview</h2>
                <p>Quick access to all hostel management modules</p>
            </div>
        </div>

        <section class="dashboard-grid">
            <!-- Student Management Card -->
            <div class="card">
                <div class="card-header">
                    <span class="card-title">Student Management</span>
                    <div class="card-icon">👨‍🎓</div>
                </div>
                <div class="card-number">120</div>
                <p class="card-desc">Active student records, room registrations, contact details, and department information.</p>
                <a href="students.html" class="card-link">View Student Directory &rarr;</a>
            </div>

            <!-- Room Management Card -->
            <div class="card">
                <div class="card-header">
                    <span class="card-title">Room Management</span>
                    <div class="card-icon">🛏️</div>
                </div>
                <div class="card-number">50 Rooms</div>
                <p class="card-desc">Room capacities, block distributions, current occupancy status, and vacant slots.</p>
                <a href="rooms.html" class="card-link">View Room Status &rarr;</a>
            </div>

            <!-- Maintenance & Complaints Card -->
            <div class="card">
                <div class="card-header">
                    <span class="card-title">Maintenance & Complaints</span>
                    <div class="card-icon">🔧</div>
                </div>
                <div class="card-number">3 Pending</div>
                <p class="card-desc">Hostel facility maintenance tickets for plumbing, electrical, carpentry, and network requests.</p>
                <a href="complaints.html" class="card-link">View Complaints &rarr;</a>
            </div>

            <!-- Notices Card -->
            <div class="card">
                <div class="card-header">
                    <span class="card-title">Hostel Notices</span>
                    <div class="card-icon">📢</div>
                </div>
                <div class="card-number">4 Active</div>
                <p class="card-desc">Official hostel circulars, maintenance schedules, dining timings, and warden updates.</p>
                <a href="notices.html" class="card-link">View Notice Board &rarr;</a>
            </div>
        </section>

        <!-- Recent Maintenance Complaints Preview -->
        <div class="page-header">
            <div class="page-title">
                <h2>Recent Maintenance Activity</h2>
                <p>Status of recently reported facility complaints</p>
            </div>
            <a href="complaints.html" class="btn btn-secondary btn-sm">View All Complaints</a>
        </div>

        <div class="table-container">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Ticket ID</th>
                        <th>Room No</th>
                        <th>Category</th>
                        <th>Description</th>
                        <th>Reported Date</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td><strong>#CMP-104</strong></td>
                        <td>Room 204 (Block A)</td>
                        <td>Electrical</td>
                        <td>Ceiling fan regulator not working</td>
                        <td>Today</td>
                        <td><span class="badge badge-warning">Pending</span></td>
                    </tr>
                    <tr>
                        <td><strong>#CMP-103</strong></td>
                        <td>Room 112 (Block B)</td>
                        <td>Plumbing</td>
                        <td>Bathroom faucet water leakage</td>
                        <td>Yesterday</td>
                        <td><span class="badge badge-info">In Progress</span></td>
                    </tr>
                    <tr>
                        <td><strong>#CMP-102</strong></td>
                        <td>2nd Floor Corridor</td>
                        <td>Wi-Fi / Network</td>
                        <td>Wi-Fi access point weak signal</td>
                        <td>2 Days Ago</td>
                        <td><span class="badge badge-success">Resolved</span></td>
                    </tr>
                </tbody>
            </table>
        </div>

        <!-- Latest Notices Preview -->
        <div class="page-header" style="margin-top: 30px;">
            <div class="page-title">
                <h2>Latest Hostel Circulars</h2>
                <p>Important announcements from hostel warden office</p>
            </div>
            <a href="notices.html" class="btn btn-secondary btn-sm">All Notices</a>
        </div>

        <div class="notice-list">
            <div class="notice-item">
                <div class="notice-header">
                    <span class="notice-title">Water Tank Cleaning and Maintenance Schedule</span>
                    <span class="notice-date">Posted on: 10-Oct-2026</span>
                </div>
                <p>Periodic water tank maintenance and filter cleaning is scheduled for Sunday between 9:00 AM and 1:00 PM. Water supply will remain paused during this period.</p>
            </div>
            <div class="notice-item">
                <div class="notice-header">
                    <span class="notice-title">Hostel Gate & Curfew Timings Reminder</span>
                    <span class="notice-date">Posted on: 08-Oct-2026</span>
                </div>
                <p>All residents are reminded that main hostel gates close at 10:00 PM. Prior written permission from the warden is mandatory for late returns.</p>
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

</body>
</html>
