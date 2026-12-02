package es.uvigo.esei.tfg.user.User;

import java.io.Serializable;

public class UserResponse implements Serializable {
    
    private long id;
    private String username;
    private String email;
    private String role;
    private String preferredLocale;

    // Constructor for JSON deserialization
    public UserResponse() {}

    public UserResponse(long id, String username, String email, String role, String preferredLocale) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.preferredLocale = preferredLocale;
    }

    // Getters and setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPreferredLocale() {
        return preferredLocale;
    }

    public void setPreferredLocale(String preferredLocale) {
        this.preferredLocale = preferredLocale;
    }
    
}
