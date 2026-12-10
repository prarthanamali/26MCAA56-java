
document.addEventListener("DOMContentLoaded", function () {


    try {
        if (!localStorage.getItem("hostel_residents")) {
            var defaultResidents = [
                { username: "student01", email: "student01@kju.edu", registeredAt: "2026-10-01" },
                { username: "rahul", email: "rahul@kju.edu", registeredAt: "2026-10-05" }
            ];
            localStorage.setItem("hostel_residents", JSON.stringify(defaultResidents, null, 2));
        }
    } catch (e) {
        console.warn("LocalStorage init note:", e);
    }


    var loginForm = document.getElementById("loginForm");
    if (loginForm) {
        loginForm.addEventListener("submit", function (event) {

            var usernameInput = document.getElementById("username");
            var passwordInput = document.getElementById("password");
            var errorBox = document.getElementById("loginErrorBox");


            clearError(errorBox, [usernameInput, passwordInput]);


            var username = usernameInput.value.trim();
            var password = passwordInput.value.trim();

            if (username === "" || username.length === 0) {
                event.preventDefault(); // Stop form submission
                displayError(errorBox, usernameInput, "Username must not be empty.");
                return;
            }

            // Rule 2: Password must not be empty
            if (password === "" || password.length === 0) {
                event.preventDefault(); // Stop form submission
                displayError(errorBox, passwordInput, "Password must not be empty.");
                return;
            }

            // Save active login session info in browser LocalStorage as JSON
            try {
                localStorage.setItem("current_user", JSON.stringify({
                    username: username,
                    loginTime: new Date().toLocaleString()
                }, null, 2));
            } catch (e) { }

            // All inputs are valid! Submission continues to the Java server.
        });
    }

    // ========================================================
    // 2. REGISTRATION FORM VALIDATION
    // ========================================================
    var registerForm = document.getElementById("registerForm");
    if (registerForm) {
        registerForm.addEventListener("submit", function (event) {
            // Get form input elements by their ID
            var usernameInput = document.getElementById("regUsername");
            var emailInput = document.getElementById("regEmail");
            var passwordInput = document.getElementById("regPassword");
            var confirmPasswordInput = document.getElementById("regConfirmPassword");
            var errorBox = document.getElementById("registerErrorBox");

            // Clear previous error styling and messages
            clearError(errorBox, [usernameInput, emailInput, passwordInput, confirmPasswordInput]);

            // Read input values
            var username = usernameInput.value.trim();
            var email = emailInput.value.trim();
            var password = passwordInput.value;
            var confirmPassword = confirmPasswordInput.value;

            // Rule 1: Username must not be empty
            if (username === "" || username.length === 0) {
                event.preventDefault(); // Stop form submission
                displayError(errorBox, usernameInput, "Username must not be empty.");
                return;
            }

            // Rule 2: Email must not be empty
            if (email === "" || email.length === 0) {
                event.preventDefault(); // Stop form submission
                displayError(errorBox, emailInput, "Email must not be empty.");
                return;
            }

            // Rule 3: Email should have a basic valid email format (contains @ and .)
            var atIndex = email.indexOf("@");
            var dotIndex = email.lastIndexOf(".");
            if (atIndex < 1 || dotIndex <= atIndex + 1 || dotIndex >= email.length - 1) {
                event.preventDefault(); // Stop form submission
                displayError(errorBox, emailInput, "Please enter a valid email address (e.g. student@kju.edu).");
                return;
            }

            // Rule 4: Password must not be empty
            if (password === "" || password.length === 0) {
                event.preventDefault(); // Stop form submission
                displayError(errorBox, passwordInput, "Password must not be empty.");
                return;
            }

            // Rule 5: Password must meet a simple minimum length requirement (at least 6 characters)
            if (password.length < 6) {
                event.preventDefault(); // Stop form submission
                displayError(errorBox, passwordInput, "Password must be at least 6 characters long.");
                return;
            }

            // Rule 6: Confirm password must match the password
            if (password !== confirmPassword) {
                event.preventDefault(); // Stop form submission
                displayError(errorBox, confirmPasswordInput, "Confirm password does not match the password.");
                return;
            }

            // Save registered resident profile into browser LocalStorage as JSON
            try {
                var storedResidents = JSON.parse(localStorage.getItem("hostel_residents") || "[]");
                var exists = false;
                for (var i = 0; i < storedResidents.length; i++) {
                    if (storedResidents[i].username.toLowerCase() === username.toLowerCase()) {
                        storedResidents[i].email = email;
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    storedResidents.push({
                        username: username,
                        email: email,
                        registeredAt: new Date().toLocaleString()
                    });
                }
                localStorage.setItem("hostel_residents", JSON.stringify(storedResidents, null, 2));
                localStorage.setItem("current_user", JSON.stringify({
                    username: username,
                    email: email,
                    registeredAt: new Date().toLocaleString()
                }, null, 2));
            } catch (e) {
                console.warn("LocalStorage save error:", e);
            }

            // All inputs are valid! Submission continues to the Java server.
        });
    }

    // ========================================================
    // HELPER FUNCTIONS FOR USER-FRIENDLY ERROR MESSAGES
    // ========================================================

    /**
     * Display a simple error message and highlight the invalid field
     */
    function displayError(errorBox, inputElement, message) {
        if (errorBox) {
            errorBox.textContent = "✕ " + message;
            errorBox.style.display = "block";
        }
        if (inputElement) {
            inputElement.classList.add("input-error");
            inputElement.focus();
        }
    }

    /**
     * Clear error messages and reset field highlights
     */
    function clearError(errorBox, inputElements) {
        if (errorBox) {
            errorBox.textContent = "";
            errorBox.style.display = "none";
        }
        if (inputElements && inputElements.length) {
            for (var i = 0; i < inputElements.length; i++) {
                if (inputElements[i]) {
                    inputElements[i].classList.remove("input-error");
                }
            }
        }
    }
});
