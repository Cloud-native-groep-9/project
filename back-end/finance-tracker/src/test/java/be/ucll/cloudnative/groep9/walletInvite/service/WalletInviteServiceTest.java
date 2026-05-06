package be.ucll.cloudnative.groep9.walletInvite.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.user.service.UserService;
import be.ucll.cloudnative.groep9.validation.BusinessException;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.model.WalletInviteId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletInviteRepository;
import be.ucll.cloudnative.groep9.wallet.service.WalletInviteService;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;

@ExtendWith(MockitoExtension.class)
public class WalletInviteServiceTest {

        @Mock
        private WalletInviteRepository walletInviteRepository;

        @Mock
        private UserService userService;

        @Mock
        private WalletService walletService;

        @InjectMocks
        private WalletInviteService walletInviteService;

        private String inValidId;
        private User fromUser;
        private User toUser;
        private Wallet wallet;
        private String walletId;
        private User outOfScopeUser;

        @BeforeEach
        void setUp() {
                inValidId = new WalletInviteId().toString();
                fromUser = new User("Raf", "raf@cloudnative.com", "@Raf1234567");
                toUser = new User("Robin", "robin@cloudnative.com", "@Robin1234567");
                wallet = new Wallet("Main Wallet");
                walletId = wallet.getId();
                outOfScopeUser = new User("Egor", "egor@cloudnative.com", "@Egor1234567");
        }

        @Test
        void given_valid_dto_when_create_then_invite_is_saved() {
                // given
                final var dto = new CreateWalletInviteDto(toUser.getEmail(), walletId);

                when(userService.getUserByEmail(fromUser.getEmail())).thenReturn(fromUser);
                when(userService.getUserByEmail(toUser.getEmail())).thenReturn(toUser);
                when(walletService.getWalletById(walletId)).thenReturn(wallet);
                when(walletInviteRepository.findAllByToUserIdAndStatus(any(), any())).thenReturn(List.of());
                when(walletInviteRepository.save(any(WalletInvite.class))).thenAnswer(i -> i.getArgument(0));

                // when
                final var result = walletInviteService.createWalletInvite(dto, fromUser.getEmail());

                // then
                assertThat(result).isNotNull();
                verify(walletInviteRepository).save(any(WalletInvite.class));
        }

        @Test
        void given_user_already_in_wallet_when_create_then_throws_business_exception() {
                // given
                final var dto = new CreateWalletInviteDto(toUser.getEmail(), walletId);
                wallet.addUserId(toUser.getId());

                when(userService.getUserByEmail(anyString())).thenReturn(fromUser, toUser);
                when(walletService.getWalletById(walletId)).thenReturn(wallet);

                // then
                assertThatThrownBy(() -> walletInviteService.createWalletInvite(dto, fromUser.getEmail()))
                                .isInstanceOf(BusinessException.class)
                                .hasMessage("This user has already been added to this wallet.");
        }

        @Test
        void given_pending_invite_exists_when_create_then_throws_business_exception() {
                // given
                final var dto = new CreateWalletInviteDto(toUser.getEmail(), walletId);
                final var existingInvite = new WalletInvite(new WalletId(UUID.fromString(walletId)),
                                new UserId(UUID.randomUUID()),
                                new UserId(UUID.fromString(toUser.getId())));

                when(userService.getUserByEmail(fromUser.getEmail())).thenReturn(fromUser);
                when(userService.getUserByEmail(toUser.getEmail())).thenReturn(toUser);
                when(walletService.getWalletById(walletId)).thenReturn(wallet);
                when(walletInviteRepository.findAllByToUserIdAndStatus(any(), eq(WalletInvite.Status.PENDING)))
                                .thenReturn(List.of(existingInvite));

                // then
                assertThatThrownBy(() -> walletInviteService.createWalletInvite(dto, fromUser.getEmail()))
                                .isInstanceOf(BusinessException.class)
                                .hasMessage("This user already has a pending invite for this wallet.");
        }

        @Test
        void given_valid_invite_when_accept_then_wallet_and_user_are_updated() {
                // given
                final var inviteId = "invite-123";
                final var invite = new WalletInvite(new WalletId(UUID.fromString(walletId)),
                                new UserId(UUID.fromString(fromUser.getId())),
                                new UserId(UUID.fromString(toUser.getId())));

                when(walletInviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));
                when(walletService.getWalletById(anyString())).thenReturn(wallet);
                when(userService.getUserByEmail(toUser.getEmail())).thenReturn(toUser);

                // when
                walletInviteService.acceptWalletInvite(inviteId, toUser.getEmail());

                // then
                assertThat(invite.getStatus()).isEqualTo(WalletInvite.Status.ACCEPTED);
                verify(walletService).addUserToWallet(eq(walletId), eq(toUser.getEmail()));
                verify(userService).save(toUser);
                verify(walletInviteRepository).save(invite);
        }

        @Test
        void given_wrong_user_when_accept_then_throws_business_exception() {
                // given
                final var inviteId = "invite-123";
                final var invite = new WalletInvite(new WalletId(UUID.randomUUID()),
                                new UserId(UUID.randomUUID()),
                                new UserId(UUID.randomUUID()));

                when(walletInviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));
                when(walletService.getWalletById(anyString())).thenReturn(wallet);
                when(userService.getUserByEmail(outOfScopeUser.getEmail())).thenReturn(outOfScopeUser);

                // then
                assertThatThrownBy(() -> walletInviteService.acceptWalletInvite(inviteId, outOfScopeUser.getEmail()))
                                .isInstanceOf(BusinessException.class)
                                .hasMessage("User doesn't match invite user");
        }

        @Test
        void given_non_existing_id_when_getById_then_throws_not_found() {
                // given
                when(walletInviteRepository.findById(inValidId)).thenReturn(Optional.empty());

                // then
                assertThatThrownBy(() -> walletInviteService.getById(inValidId))
                                .isInstanceOf(NotFoundException.class)
                                .hasMessageContaining("WalletInvite not found");
        }

        @Test
        void given_invite_when_decline_then_status_is_declined() {
                // given
                final var invite = new WalletInvite(
                                new WalletId(UUID.fromString(wallet.getId())),
                                new UserId(UUID.randomUUID()),
                                new UserId(UUID.fromString(toUser.getId())));
                final var inviteId = invite.getId();

                when(walletInviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));
                when(userService.getUserByEmail(toUser.getEmail())).thenReturn(toUser);

                // when
                walletInviteService.declineWalletInvite(inviteId, toUser.getEmail());

                // then
                assertThat(invite.getStatus()).isEqualTo(WalletInvite.Status.DECLINED);
                verify(walletInviteRepository).save(invite);
                verifyNoInteractions(walletService);
        }

        @Test
        void given_mismatching_user_when_decline_then_throws_business_exception() {
                // given
                final var invite = new WalletInvite(
                                new WalletId(UUID.randomUUID()),
                                new UserId(UUID.randomUUID()),
                                new UserId(UUID.randomUUID()));
                final var inviteId = invite.getId();

                when(walletInviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));
                when(userService.getUserByEmail(outOfScopeUser.getEmail())).thenReturn(outOfScopeUser);

                // then
                assertThatThrownBy(() -> walletInviteService.declineWalletInvite(inviteId, outOfScopeUser.getEmail()))
                                .isInstanceOf(BusinessException.class)
                                .hasMessage("User doesn't match invite user");
        }

        @Test
        void given_pending_invites_when_getPending_then_returns_mapped_dtos() {
                // given
                final var invite = new WalletInvite(
                                new WalletId(UUID.fromString(wallet.getId())),
                                new UserId(UUID.fromString(fromUser.getId())),
                                new UserId(UUID.fromString(toUser.getId())));

                when(userService.getUserByEmail(toUser.getEmail())).thenReturn(toUser);
                when(walletInviteRepository.findAllByToUserIdAndStatus(toUser.getId(), WalletInvite.Status.PENDING))
                                .thenReturn(List.of(invite));
                when(userService.getUserById(fromUser.getId())).thenReturn(fromUser);
                when(userService.getUserById(toUser.getId())).thenReturn(toUser);
                when(walletService.getWalletById(wallet.getId())).thenReturn(wallet);

                // when
                final var results = walletInviteService.getPendingWalletInvites(toUser.getEmail());

                // then
                assertThat(results).hasSize(1);
                assertThat(results.get(0).fromUserEmail()).isEqualTo(fromUser.getEmail());
                assertThat(results.get(0).walletName()).isEqualTo(wallet.getName());
        }
}
