package be.ucll.cloudnative.groep9.wallet.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateWalletDto(
                @NotBlank(message = "Wallet name cannot be blank.") String name,
                @NotNull(message = "Budget is required.") @PositiveOrZero(message = "Budget cannot be negative.") BigDecimal budget,
                @NotNull(message = "Balance cannot be null.") BigDecimal balance) {

}
