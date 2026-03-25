package be.ucll.cloudnative.groep9.wallet.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public record ChangeBudgetDto(
        @NotBlank(message = "Wallet id cannot be blank.") UUID id,

        @NotBlank(message = "Budget cannot be blank.") BigDecimal budget) {

}
