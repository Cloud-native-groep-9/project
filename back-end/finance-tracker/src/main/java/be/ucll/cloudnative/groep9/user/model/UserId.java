package be.ucll.cloudnative.groep9.user.model;

import java.io.Serializable;
import java.util.UUID;

import org.springframework.util.Assert;

import com.fasterxml.jackson.annotation.JsonValue;

public record UserId(UUID id) implements Serializable {

    public UserId {
        Assert.notNull(id, "UserId cannot be null.");
    }

    public UserId() {
        this(UUID.randomUUID());
    }

    @JsonValue
    @Override
    public String toString() {
        return id.toString();
    }
}
