package be.ucll.cloudnative.groep9.wallet.model;

import java.io.Serializable;
import java.util.UUID;

import org.springframework.util.Assert;

import com.fasterxml.jackson.annotation.JsonValue;

public record WalletId(UUID id) implements Serializable {

    public WalletId {
        Assert.notNull(id, "WalletId cannot be null.");
    }

    public WalletId() {
        this(UUID.randomUUID());
    }

    @JsonValue
    @Override
    public String toString() {
        return id.toString();
    }
}
