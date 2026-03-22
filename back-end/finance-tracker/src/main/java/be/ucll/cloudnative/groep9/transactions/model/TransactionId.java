package be.ucll.cloudnative.groep9.transactions.model;

import org.springframework.util.Assert;

import java.util.UUID;

public record TransactionId(UUID id) {

    public TransactionId {
        Assert.notNull(id, "TransactionId cannot be null.");
    }

    public TransactionId() {
        this(UUID.randomUUID());
    }
}
