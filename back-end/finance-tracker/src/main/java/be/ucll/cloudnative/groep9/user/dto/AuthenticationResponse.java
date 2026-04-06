package be.ucll.cloudnative.groep9.user.dto;

public record AuthenticationResponse(
                String message,
                String token,
                String userId,
                String email,
                String name) {
}
