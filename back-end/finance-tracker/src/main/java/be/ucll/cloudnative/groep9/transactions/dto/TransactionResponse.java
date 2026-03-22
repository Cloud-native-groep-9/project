package be.ucll.cloudnative.groep9.transactions.dto;

import java.math.BigDecimal;
import java.util.List;

import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;

public record TransactionResponse(
        String id,
        BigDecimal amount,
        String description,
        Category category,
        List<String> walletIds) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(
                t.getId().toString(),
                t.getAmount(),
                t.getDescription(),
                t.getCategory(),
                t.getWallets().stream()
                        .map(w -> w.getId().toString())
                        .toList());
    }
}
