package be.ucll.cloudnative.groep9.transactions.model;

import java.util.UUID;

import org.springframework.util.Assert;

import com.fasterxml.jackson.annotation.JsonValue;

public record TransactionId(UUID id) {

    public TransactionId {
        Assert.notNull(id, "TransactionId cannot be null.");
    }

    public TransactionId() {
        this(UUID.randomUUID());
    }

    @JsonValue
    public UUID id() {
        return id;
    }
}
