package be.ucll.cloudnative.groep9.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserDTO(
        @NotBlank(message = "Name cannot be blank.")
        String name,

        @Email(message = "Invalid email format.")
        @NotBlank(message = "Email cannot be blank.")
        String email,

        @NotBlank(message = "Password cannot be blank.")
        String password

) {}

