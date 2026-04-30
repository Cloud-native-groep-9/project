package be.ucll.cloudnative.groep9.wallet.model;

import java.io.Serializable;
import java.util.UUID;

import org.springframework.util.Assert;

import com.fasterxml.jackson.annotation.JsonValue;

public record WalletInviteId(UUID id) implements Serializable {

    public WalletInviteId {
        Assert.notNull(id, "WalletInviteId cannot be null.");
    }

    public WalletInviteId() {
        this(UUID.randomUUID());
    }

    @JsonValue
    @Override
    public String toString() {
        return id.toString();
    }
}
