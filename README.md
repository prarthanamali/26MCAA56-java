# KJU HOSTEL - Hostel Maintenance and Management System

## Phase 1, Phase 2, Phase 3 & Phase 4 Implementation Guide

Welcome to the **KJU Hostel Maintenance and Management System**. This is a college-level, beginner-friendly web application built with core Java, Servlets, JSP, and Apache Tomcat (no heavy frameworks or complex databases).

---

## 📁 Project Structure (Phase 4)

```text
c:\kju hostel maintaiance\ (or c:\hostel sys\)
├── src\
│   ├── model\
│   │   └── User.java                 # Entity class (username, email, password, toJson)
│   ├── service\
│   │   ├── UserService.java          # Service interface (validation, auth, registration)
│   │   └── UserServiceImpl.java      # Business logic & in-memory resident registry
│   ├── exception\
│   │   └── ValidationException.java  # Custom checked exception for input validation
│   ├── servlet\
│   │   ├── LoginServlet.java         # Phase 4: doGet/doPost, server validation & HttpSession
│   │   ├── RegisterServlet.java      # Phase 4: doGet/doPost & server-side registration
│   │   └── LogoutServlet.java        # Phase 4: session.invalidate() & logout redirect
│   └── HostelApp.java                # Phase 1-3 standalone runner (preserved)
├── web\
│   ├── WEB-INF\
│   │   ├── classes\                  # Compiled servlet and model classes
│   │   └── web.xml                   # Phase 4: Servlet deployment descriptor
│   ├── css\
│   │   └── style.css                 # Clean, modern stylesheet
│   ├── js\
│   │   └── validation.js             # Phase 3: Client-side JavaScript validation
│   ├── dashboard.jsp                 # Phase 4: Protected JSP Dashboard with HttpSession
│   ├── login.jsp                     # Phase 4: Login page with server messages & JS validation
│   ├── register.jsp                  # Phase 4: Register page with server messages & JS validation
│   ├── index.html                    # Public Home page
│   ├── students.html                 # Student Management Directory
│   ├── rooms.html                    # Room Management
│   ├── complaints.html               # Maintenance & Complaints
│   ├── notices.html                  # Hostel Notice Board
│   └── about.html                    # About KJU Hostel
├── apache-tomcat-10.1.61\            # Pre-configured Apache Tomcat 10 Web Server
├── bin\                              # Compiled Java class files
├── run.bat                           # 1-Click script to compile, deploy & launch Tomcat
├── compile.bat                       # Standalone compilation & deployment script
├── run.ps1                           # PowerShell runner
└── README.md                         # Project documentation & viva guide
```

---

## 🎯 Phase 4 Requirements Implemented

### 1. Process Registration and Login Using Servlets (GET/POST)
- **`servlet.LoginServlet`**:
  - `doGet()`: Displays or forwards to `login.jsp`. If already logged in, redirects to `dashboard.jsp`.
  - `doPost()`: Extracts `username` and `password`, validates via `UserService`, creates session, and redirects to `dashboard.jsp`.
- **`servlet.RegisterServlet`**:
  - `doGet()`: Forwards to `register.jsp`.
  - `doPost()`: Extracts registration details, invokes `userService.registerUser()`, and on success forwards to `login.jsp` with a success notice.

### 2. Validate Credentials on the Server Side
- Never relies exclusively on client-side validation.
- Validates on the server using `UserService.authenticate(user)`:
  - Non-empty checks on username and password.
  - Length requirements (minimum 3 characters for username, minimum 4 for login password, minimum 6 for registration).
  - Matches credentials against in-memory resident registry.
  - Throws `ValidationException` with clear, user-friendly messages on failure.

### 3. Implement Session Tracking Using `HttpSession`
- When login succeeds:
  ```java
  HttpSession session = request.getSession(true);
  session.setAttribute("username", username.trim());
  ```
- Stores resident credentials in `HttpSession`.
- If login fails:
  - Error message is attached via `request.setAttribute("errorMessage", ...)`.
  - No session is created.

### 4. Create a JSP Page for the User Dashboard (`dashboard.jsp`)
- Displays:
  - KJU Hostel Portal.
  - Welcome banner displaying `<%= username %>` from `session.getAttribute("username")`.
  - Active session indicator and registered email.
  - All existing modules: Students, Rooms, Complaints, and Notices.
  - Recent Maintenance Complaints table and Notice circulars.

### 5. Restrict Dashboard Access Without Login
- Server-side check at the top of `dashboard.jsp`:
  ```jsp
  <%
      HttpSession userSession = request.getSession(false);
      if (userSession == null || userSession.getAttribute("username") == null) {
          response.sendRedirect("login.jsp");
          return;
      }
      String username = (String) userSession.getAttribute("username");
  %>
  ```
- Anyone attempting to open `http://localhost:8080/dashboard.jsp` without an active session is immediately redirected to `login.jsp`.

### 6. Implement Logout and Session Invalidation (`LogoutServlet`)
- When the resident clicks **Logout**:
  ```java
  HttpSession session = request.getSession(false);
  if (session != null) {
      session.invalidate();
  }
  response.sendRedirect("login.jsp?logout=true");
  ```
- Session is completely invalidated on the server.
- Navigating back to protected pages immediately redirects to the login screen.

### 7. Deploy and Execute on a Web Server (Apache Tomcat 10)
- Configured with `web.xml` deployment descriptor (Jakarta Servlet 6.0).
- Deployed to Tomcat `webapps/ROOT/` so the application runs at `http://localhost:8080/`.

---

## 🚀 How to Run the Application

### Option 1: 1-Click Run (Recommended)
1. Double-click **`run.bat`** in the project folder.
2. The script will:
   - Compile all Java packages (`model`, `service`, `exception`, `servlet`).
   - Deploy classes and web pages to Tomcat `webapps/ROOT/`.
   - Start Apache Tomcat 10.
   - Automatically launch your browser at **`http://localhost:8080`**.

### Option 2: Using Terminal (PowerShell)
```powershell
.\run.ps1
```

### Option 3: Manual Compilation & Tomcat Startup
```cmd
# 1. Compile
javac -cp "apache-tomcat-10.1.61\lib\servlet-api.jar;bin" -d bin src\model\*.java src\exception\*.java src\service\*.java src\servlet\*.java
javac -cp "apache-tomcat-10.1.61\lib\servlet-api.jar;bin" -d web\WEB-INF\classes src\model\*.java src\exception\*.java src\service\*.java src\servlet\*.java

# 2. Deploy
xcopy /E /I /Y "web\*" "apache-tomcat-10.1.61\webapps\ROOT\"

# 3. Start Tomcat
apache-tomcat-10.1.61\bin\catalina.bat run
```

---

## 🔑 Test Accounts
- **Default Accounts:**
  - `student01` / `password123`
  - `rahul` / `1234`
- **Or Register a new resident:** Click **Register** on the top right navigation.

---

## 🎓 College Viva / Project Explanation Guide (Phase 4)

1. **What is a Servlet and why did we use `doGet()` and `doPost()`?**
   - *"A Servlet is a server-side Java class that handles HTTP requests and generates responses. We use `doGet()` to safely retrieve and display web pages (like `login.jsp`), and `doPost()` to process submitted sensitive form data (like usernames and passwords) without exposing them in the browser URL bar."*

2. **How does `HttpSession` work in this project?**
   - *"When a resident logs in successfully in `LoginServlet`, the server calls `request.getSession(true)` and stores the username in the session using `session.setAttribute("username", username)`. Tomcat assigns a unique session ID (`JSESSIONID`) via an HTTP cookie. On subsequent requests, the server uses this ID to recognize the logged-in resident."*

3. **How is the JSP dashboard protected from unauthorized access?**
   - *"At the very beginning of `dashboard.jsp`, we call `request.getSession(false)`. If no session exists or if `session.getAttribute("username")` is null, the JSP issues a server-side redirect `response.sendRedirect("login.jsp")` and stops execution with `return;`. This ensures the page cannot be accessed directly by URL without logging in."*

4. **What happens during Logout?**
   - *"The `LogoutServlet` calls `session.invalidate()`, which completely destroys the user's session data on the server. The user is redirected to `login.jsp?logout=true`. If they click the browser back button or try accessing `dashboard.jsp`, the protection logic blocks them."*

5. **Why do we need server-side validation when client-side JavaScript validation is already present?**
   - *"Client-side JavaScript validation (Phase 3) provides instant UI feedback to the user. However, client-side validation can easily be bypassed by disabling JavaScript or using tools like Postman/curl. Server-side validation in `UserService` (Phase 2 & 4) guarantees security and data integrity."*
