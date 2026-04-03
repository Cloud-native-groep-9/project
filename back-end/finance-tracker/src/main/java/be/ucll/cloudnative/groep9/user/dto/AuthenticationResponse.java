package be.ucll.cloudnative.groep9.user.dto;

import be.ucll.cloudnative.groep9.user.model.UserId;

public record AuthenticationResponse(
        String message,
        String token,
        UserId userId,
        String email,
        String name) {
}
