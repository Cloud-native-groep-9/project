package be.ucll.cloudnative.groep9.user.model;

import org.springframework.util.Assert;

import java.util.UUID;

public record UserId(UUID id) {

    public UserId {
        Assert.notNull(id, "UserId cannot be null.");
    }

    public UserId() {
        this(UUID.randomUUID());
    }
}
