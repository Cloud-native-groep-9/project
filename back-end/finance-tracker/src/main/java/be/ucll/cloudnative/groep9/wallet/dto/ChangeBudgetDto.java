package be.ucll.cloudnative.groep9.wallet.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

public record ChangeBudgetDto(
                @NotNull(message = "Wallet id cannot be blank.") String id,
                @NotNull(message = "Budget cannot be blank.") BigDecimal budget) {
}
