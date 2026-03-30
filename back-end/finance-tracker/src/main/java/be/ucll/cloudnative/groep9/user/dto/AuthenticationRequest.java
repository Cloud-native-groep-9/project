package be.ucll.cloudnative.groep9.user.dto;

public record AuthenticationRequest(
        String email,
        String password
){
}
