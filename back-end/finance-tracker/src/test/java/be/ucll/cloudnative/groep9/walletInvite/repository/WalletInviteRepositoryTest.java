package be.ucll.cloudnative.groep9.walletInvite.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.model.WalletInviteStatus;
import be.ucll.cloudnative.groep9.wallet.repository.WalletInviteRepository;

@SpringBootTest
public class WalletInviteRepositoryTest {

    @Autowired
    private WalletInviteRepository walletInviteRepository;

    private final UserId userA = new UserId(UUID.randomUUID());
    private final UserId userB = new UserId(UUID.randomUUID());
    private final WalletId walletId = new WalletId(UUID.randomUUID());

    @AfterEach
    void cleanup() {
        walletInviteRepository.deleteAll();
    }

    @Test
    void given_multiple_invites_when_findAllByToUserId_then_return_only_matching_invites() {
        // given
        final var invite1 = new WalletInvite(walletId, userA, userB);
        final var invite2 = new WalletInvite(walletId, userB, userA);
        walletInviteRepository.save(invite1);
        walletInviteRepository.save(invite2);

        // when
        final var results = walletInviteRepository.findAllByToUserId(userB.toString());

        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getToUserId()).isEqualTo(userB);
    }

    @Test
    void given_invites_with_different_statuses_when_findAllByToUserIdAndStatus_then_filter_correctly() {
        // given
        final var invite1 = new WalletInvite(walletId, userA, userB);
        invite1.setStatus(WalletInviteStatus.ACCEPTED);

        final var invite2 = new WalletInvite(walletId, userA, userB);

        walletInviteRepository.save(invite1);
        walletInviteRepository.save(invite2);

        // when
        final var results = walletInviteRepository.findAllByToUserIdAndStatus(
                userB.toString(),
                WalletInviteStatus.PENDING);

        // then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getStatus()).isEqualTo(WalletInviteStatus.PENDING);
    }

    @Test
    void given_existing_invite_when_findFirstById_then_return_exact_invite() {
        // given
        final var invite = new WalletInvite(walletId, userA, userB);
        walletInviteRepository.save(invite);
        final String generatedId = invite.getId();

        // when
        final var found = walletInviteRepository.findFirstById(generatedId);

        // then
        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(generatedId);
        assertThat(found.getWalletId()).isEqualTo(walletId);
    }

    @Test
    void given_non_existing_id_when_findFirstById_then_return_null() {
        // when
        final var found = walletInviteRepository.findFirstById("non-existent-id");

        // then
        assertThat(found).isNull();
    }
}
