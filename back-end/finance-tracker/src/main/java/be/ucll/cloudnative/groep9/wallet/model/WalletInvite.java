package be.ucll.cloudnative.groep9.wallet.model;

import java.util.Objects;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;

import be.ucll.cloudnative.groep9.user.model.UserId;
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

    @NotNull
    private WalletId walletId;

    @NotNull
    private UserId fromUserId;

    @NotNull
    private UserId toUserId;

    @NotNull
    private Status status;

    public WalletInvite(WalletId walletId, UserId fromUserId, UserId toUserId) {
        this.id = new WalletInviteId().toString();
        setWalletId(walletId);
        setFromUserId(fromUserId);
        setToUserId(toUserId);
        setStatus(Status.PENDING);
    }

    @PersistenceCreator
    WalletInvite(WalletInviteId id, WalletId walletId, UserId fromUserId, UserId toUserId, Status status) {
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
        this.walletId = walletId;
    }

    public UserId getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(UserId fromUserId) {
        this.fromUserId = fromUserId;
    }

    public UserId getToUserId() {
        return toUserId;
    }

    public void setToUserId(UserId toUserId) {
        this.toUserId = toUserId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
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
