package be.ucll.cloudnative.groep9.transactions.dto;

import java.math.BigDecimal;
import java.util.List;

import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record TransactionInput(
                @NotBlank(message = "Amount is required") @Positive(message = "Amount must be greater than 0") BigDecimal amount,
                String description,
                @NotBlank(message = "Category is required") Category category,
                List<WalletId> walletIds,
                TransactionId id) {
}
