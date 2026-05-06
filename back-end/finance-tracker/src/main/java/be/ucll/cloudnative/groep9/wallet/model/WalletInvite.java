package be.ucll.cloudnative.groep9.wallet.model;

import java.util.Objects;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;

import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.validation.DomainValidationException;
import jakarta.validation.constraints.NotNull;

@Container(containerName = "wallet_invites")
public class WalletInvite {

    public enum Status {
        PENDING,
        ACCEPTED,
        DECLINED
    }

    @Id
    @PartitionKey
    private String id;

    @NotNull(message = "WalletId is required.")
    private WalletId walletId;

    @NotNull(message = "From user id is required.")
    private UserId fromUserId;

    @NotNull(message = "To user id is required.")
    private UserId toUserId;

    @NotNull(message = "Status is required.")
    private Status status;

    public WalletInvite(WalletId walletId, UserId fromUserId, UserId toUserId) {
        this.id = new WalletInviteId().toString();
        setWalletId(walletId);
        setFromUserId(fromUserId);
        setToUserId(toUserId);
        setStatus(WalletInvite.Status.PENDING);
    }

    @PersistenceCreator
    WalletInvite(WalletInviteId id, WalletId walletId, UserId fromUserId, UserId toUserId, WalletInvite.Status status) {
        this.id = id.toString();

        setWalletId(walletId);
        setFromUserId(fromUserId);
        setToUserId(toUserId);
        setStatus(status);
    }

    protected WalletInvite() {

    }

    public String getId() {
        return id;
    }

    public WalletId getWalletId() {
        return walletId;
    }

    public void setWalletId(WalletId walletId) {
        if (walletId == null)
            throw new DomainValidationException("WalletId cannot be null");
        this.walletId = walletId;
    }

    public UserId getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(UserId fromUserId) {
        if (fromUserId == null)
            throw new DomainValidationException("FromUserId cannot be null");
        if (Objects.equals(fromUserId, this.toUserId))
            throw new DomainValidationException("FromUserId cannot be the same as ToUserId");
        this.fromUserId = fromUserId;
    }

    public UserId getToUserId() {
        return toUserId;
    }

    public void setToUserId(UserId toUserId) {
        if (toUserId == null)
            throw new DomainValidationException("ToUserId cannot be null");
        if (Objects.equals(toUserId, this.fromUserId))
            throw new DomainValidationException("ToUserId cannot be the same as FromUserId");
        this.toUserId = toUserId;
    }

    public WalletInvite.Status getStatus() {
        return status;
    }

    public void setStatus(WalletInvite.Status status) {
        if (status == null)
            throw new DomainValidationException("Status cannot be null");
        this.status = status;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        final var walletInvite = (WalletInvite) o;
        return Objects.equals(id, walletInvite.id);
    }
}
