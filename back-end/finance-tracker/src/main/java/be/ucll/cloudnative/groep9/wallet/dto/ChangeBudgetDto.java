package be.ucll.cloudnative.groep9.wallet.dto;

import java.math.BigDecimal;

import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import jakarta.validation.constraints.NotNull;

public record ChangeBudgetDto(
                @NotNull(message = "Wallet id cannot be blank.") WalletId id,
                @NotNull(message = "Budget cannot be blank.") BigDecimal budget) {

}
