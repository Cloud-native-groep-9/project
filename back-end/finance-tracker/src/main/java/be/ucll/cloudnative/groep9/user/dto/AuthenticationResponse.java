package be.ucll.cloudnative.groep9.user.dto;


public record AuthenticationResponse(String message, String token, String userId, String email, String name) {
    public AuthenticationResponse(String message, String token, String userId,String email, String name) {
        this.message = message;
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.name = name;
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
}
