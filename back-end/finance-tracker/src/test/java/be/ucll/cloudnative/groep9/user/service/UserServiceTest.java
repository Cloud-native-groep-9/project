package be.ucll.cloudnative.groep9.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.azure.cosmos.models.PartitionKey;

import be.ucll.cloudnative.groep9.user.dto.UserInput;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private WalletService walletService;

    @InjectMocks
    private UserService userService;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private User user;
    private String userId;
    private String email;

    @BeforeEach
    void init() {
        user = new User("Raf", "raf@cloudnative.com", "@Raf1234567");
        userId = user.getId();
        email = "non.existing@cloudnative.com";
    }

    @Test
    void given_users_in_repository_when_getAllUsers_then_all_users_are_returned() {
        // given
        User user2 = new User("Robin", "robin@cloudnative.com", "@Robin1234567");

        // when
        when(userRepository.findAll()).thenReturn(List.of(user, user2));
        List<User> users = userService.getAllUsers();

        // then
        assertThat(users).containsExactly(user, user2);
        verify(userRepository).findAll();
    }

    @Test
    void given_existing_userId_when_getUserById_then_user_is_returned() {
        // given + when
        when(userRepository.findById(userId.toString())).thenReturn(Optional.of(user));
        User foundUser = userService.getUserById(userId.toString());

        // then
        assertThat(foundUser).isEqualTo(user);
        verify(userRepository).findById(userId.toString());
    }

    @Test
    void given_non_existing_userId_when_getUserById_then_NotFoundException_is_thrown() {
        // given
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> userService.getUserById(userId)).isInstanceOf(NotFoundException.class)
                .hasMessage("User not found: " + userId);
        verify(userRepository).findById(userId);
    }

    @Test
    void given_existing_name_when_getUserByName_then_matching_users_are_returned() {
        // given
        User user2 = new User("Raf", "raf2@cloudnative.com", "@Raf7654321");

        // when
        when(userRepository.findByName("Raf")).thenReturn(List.of(user, user2));
        List<User> users = userService.getUsersByName("Raf");

        // then
        assertThat(users).containsExactly(user, user2);
        verify(userRepository).findByName("Raf");
    }

    @Test
    void given_existing_email_when_getUserByEmail_then_user_is_returned() {
        // given + when
        when(userRepository.findByEmail("raf@cloudnative.com")).thenReturn(Optional.of(user));
        User foundUser = userService.getUserByEmail("raf@cloudnative.com");

        // then
        assertThat(foundUser).isEqualTo(user);
        verify(userRepository).findByEmail("raf@cloudnative.com");
    }

    @Test
    void given_non_existing_email_when_getUserByEmail_then_NotFoundException_is_thrown() {
        // given
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> userService.getUserByEmail(email)).isInstanceOf(NotFoundException.class)
                .hasMessage("User not found: " + email);
        verify(userRepository).findByEmail(email);
    }

    @Test
    void given_existing_user_when_updateUser_then_user_is_updated_and_saved() {
        // given
        // We mappen de data naar het verwachte UserInput record
        UserInput input = new UserInput(
                "Robin",
                "robin@cloudnative.com",
                "@Robin1234567",
                null,
                userId.toString());

        when(userRepository.findById(userId.toString())).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("@Robin1234567")).thenReturn("encodedUpdatedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        User result = userService.updateUser(input);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Robin");
        assertThat(result.getEmail()).isEqualTo("robin@cloudnative.com");
        assertThat(result.getPassword()).isEqualTo("encodedUpdatedPassword");

        verify(userRepository).findById(userId.toString());
        verify(passwordEncoder).encode("@Robin1234567");
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getName()).isEqualTo("Robin");
        assertThat(savedUser.getPassword()).isEqualTo("encodedUpdatedPassword");
    }

    @Test
    void given_non_existing_user_when_updateUser_then_NotFoundException_is_thrown() {
        // given
        UserInput input = new UserInput(
                "Robin",
                "robin@cloudnative.com",
                "@Robin1234567",
                null,
                userId.toString());

        when(userRepository.findById(userId.toString())).thenReturn(Optional.empty());

        // when + then
        // Omdat de service een NotFoundException gooit, moeten we dit asserten
        assertThrows(NotFoundException.class, () -> {
            userService.updateUser(input);
        });

        verify(userRepository).findById(userId.toString());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void given_user_with_wallets_with_multiple_users_when_delete_then_user_removed_from_wallets() {
        // given
        final var wallet = new Wallet("Main wallet");
        wallet.addUserId(userId);
        wallet.addUserId("other-user-id");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(walletService.getWalletsByUserId(userId)).thenReturn(List.of(wallet));

        // when
        final var response = userService.delete(userId);

        // then
        assertThat(response.message()).isEqualTo("User deleted successfully");
        verify(walletService).handleWalletOnUserDelete(wallet, userId);
        verify(userRepository).deleteById(eq(userId), any(PartitionKey.class));
    }

    @Test
    void given_user_with_wallets_with_single_user_when_delete_then_wallet_and_transactions_deleted() {
        // given
        final var wallet = new Wallet("Main wallet");
        wallet.addUserId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(walletService.getWalletsByUserId(userId)).thenReturn(List.of(wallet));

        // when
        final var response = userService.delete(userId);

        // then
        assertThat(response.message()).isEqualTo("User deleted successfully");
        verify(walletService).handleWalletOnUserDelete(wallet, userId);
        verify(userRepository).deleteById(eq(userId), any(PartitionKey.class));
    }

    @Test
    void given_user_with_no_wallets_when_delete_then_only_user_deleted() {
        // given
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(walletService.getWalletsByUserId(userId)).thenReturn(List.of());

        // when
        final var response = userService.delete(userId);

        // then
        assertThat(response.message()).isEqualTo("User deleted successfully");
        verify(walletService, never()).handleWalletOnUserDelete(any(), any());
        verify(userRepository).deleteById(eq(userId), any(PartitionKey.class));
    }

    @Test
    void given_non_existing_userId_when_delete_then_exception_is_thrown() {
        // given
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // then
        assertThatThrownBy(() -> userService.delete(userId))
                .isInstanceOf(NotFoundException.class);
        verify(userRepository).findById(userId);
    }
}