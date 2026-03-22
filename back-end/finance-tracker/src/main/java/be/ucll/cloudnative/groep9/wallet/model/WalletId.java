package be.ucll.cloudnative.groep9.wallet.model;

import java.util.UUID;

import org.springframework.util.Assert;

public record WalletId(UUID id) {

    public WalletId {
        Assert.notNull(id, "WalletId cannot be null.");
    }

    public WalletId() {
        this(UUID.randomUUID());
    }
}
