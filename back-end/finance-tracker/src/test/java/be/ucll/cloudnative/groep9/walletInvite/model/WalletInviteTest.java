package be.ucll.cloudnative.groep9.walletInvite.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.validation.DomainValidationException;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.model.WalletInviteStatus;

public class WalletInviteTest {

    private final WalletId walletId = new WalletId(UUID.randomUUID());
    private final UserId fromUserId = new UserId(UUID.randomUUID());
    private final UserId toUserId = new UserId(UUID.randomUUID());

    private WalletInvite invite;

    @BeforeEach
    void init() {
        invite = new WalletInvite(walletId, fromUserId, toUserId);
    }

    @Test
    void given_valid_data_when_created_then_invite_has_pending_status_and_generated_id() {
        assertThat(invite.getId()).isNotNull();
        assertThat(invite.getWalletId()).isEqualTo(walletId);
        assertThat(invite.getFromUserId()).isEqualTo(fromUserId);
        assertThat(invite.getToUserId()).isEqualTo(toUserId);
        assertThat(invite.getStatus()).isEqualTo(WalletInviteStatus.PENDING);
    }

    @Test
    void given_null_values_when_created_then_exception_is_thrown() {
        assertThatThrownBy(() -> new WalletInvite(null, fromUserId, toUserId))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("WalletId cannot be null");

        assertThatThrownBy(() -> new WalletInvite(walletId, null, toUserId))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("FromUserId cannot be null");

        assertThatThrownBy(() -> new WalletInvite(walletId, fromUserId, null))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("ToUserId cannot be null");
    }

    @Test
    void given_same_user_ids_when_created_then_exception_is_thrown() {
        assertThatThrownBy(() -> new WalletInvite(walletId, fromUserId, fromUserId))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("cannot be the same");
    }

    @Test
    void given_valid_status_when_updated_then_status_changes() {
        invite.setStatus(WalletInviteStatus.ACCEPTED);
        assertThat(invite.getStatus()).isEqualTo(WalletInviteStatus.ACCEPTED);

        invite.setStatus(WalletInviteStatus.DECLINED);
        assertThat(invite.getStatus()).isEqualTo(WalletInviteStatus.DECLINED);
    }

    @Test
    void given_null_status_when_updated_then_exception_is_thrown() {
        assertThatThrownBy(() -> invite.setStatus(null))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Status cannot be null");
    }
}
