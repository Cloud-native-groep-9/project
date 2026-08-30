package be.ucll.cloudnative.groep9.transactions.dto;

import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record TransactionDto(
        String id,
        Instant transactionDate,
        BigDecimal amount,
        String description,
        Category category,
        List<String> walletIds
) {
    public static TransactionDto from (Transaction transaction) {
        return new TransactionDto(
                transaction.getId(),
                transaction.getTransactionDate(),
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getCategory(),
                List.copyOf(transaction.getWalletIds())
        );
    }
}
