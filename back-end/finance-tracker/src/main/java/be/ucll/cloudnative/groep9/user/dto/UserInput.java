package be.ucll.cloudnative.groep9.user.dto;

import java.util.List;

import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserInput(
        @NotBlank(message = "Name is required") String name,
        @Email(message = "Invalid email format") @NotBlank(message = "Email is required") String email,
        @NotNull(message = "Password is required") String password,
        List<WalletId> walletIds,
        UserId id) {
}
