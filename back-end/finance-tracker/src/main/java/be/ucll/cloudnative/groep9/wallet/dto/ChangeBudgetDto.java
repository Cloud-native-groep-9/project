package be.ucll.cloudnative.groep9.wallet.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record ChangeBudgetDto(
        @NotNull(message = "Wallet id cannot be blank.") UUID id,

        @NotNull(message = "Budget cannot be blank.") BigDecimal budget) {

}
