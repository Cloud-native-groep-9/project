package be.ucll.cloudnative.groep9.user.dto;

import be.ucll.cloudnative.groep9.user.model.Role;

public record AuthenticationResponse(String message, String token, String userId, String email, String name, String role) {
    public AuthenticationResponse(String message, String token, String userId,String email, String name, String role) {
        this.message = message;
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.role = "user";
    }
    public String getMessage() {
        return message;
    }
    public String getToken() {
        return token;
    }
    public Long getId() {
        return Long.parseLong(userId);
    }
    public String getEmail() {
        return email;
    }
    public Role getRole() {
        return Role.valueOf(role.toUpperCase());
    }
}
