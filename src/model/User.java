package model;

public class User {

    private String username;
    private String email;
    private String password;

    public User() {
        this.username = "";
        this.email = "";
        this.password = "";
    }

    public User(String username, String password) {
        this.username = username;
        this.email = "";
        this.password = password;
    }

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // Getter for username
    public String getUsername() {
        return username;
    }

    // Setter for username
    public void setUsername(String username) {
        this.username = username;
    }

    // Getter for email
    public String getEmail() {
        return email;
    }

    // Setter for email
    public void setEmail(String email) {
        this.email = email;
    }

    // Getter for password
    public String getPassword() {
        return password;
    }

    // Setter for password
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Check if username is empty
     */
    public boolean isUsernameEmpty() {
        if (this.username == null) {
            return true;
        }
        if (this.username.trim().isEmpty()) {
            return true;
        }
        if (this.username.trim().length() == 0) {
            return true;
        }
        return false;
    }

    /**
     * Check if email is empty
     */
    public boolean isEmailEmpty() {
        if (this.email == null) {
            return true;
        }
        if (this.email.trim().isEmpty()) {
            return true;
        }
        if (this.email.trim().length() == 0) {
            return true;
        }
        return false;
    }

    public boolean isPasswordEmpty() {
        if (this.password == null) {
            return true;
        }
        if (this.password.trim().isEmpty()) {
            return true;
        }
        if (this.password.trim().length() == 0) {
            return true;
        }
        return false;
    }

    public boolean matches(String validUsername, String validPassword) {
        if (this.username != null && this.password != null) {
            return this.username.equals(validUsername) && this.password.equals(validPassword);
        }
        return false;
    }

    public String toJson() {
        return "{\n"
                + "  \"username\": \"" + (username != null ? username : "") + "\",\n"
                + "  \"email\": \"" + (email != null ? email : "") + "\"\n"
                + "}";
    }
}
