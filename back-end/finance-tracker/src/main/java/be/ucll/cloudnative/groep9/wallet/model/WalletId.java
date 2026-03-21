package be.ucll.cloudnative.groep9.wallet.model;

import org.springframework.util.Assert;

import java.util.UUID;

public record WalletId(UUID id) {

    public WalletId {
        Assert.notNull(id, "WalletId cannot be null.");
    }

    public WalletId() {
        this(UUID.randomUUID());
    }
}
