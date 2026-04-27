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
        ;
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
        List<User> users = userService.getUserByName("Raf");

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
    void given_userId_when_deleteUser_then_repository_deletes_user() {
        // given
        when(userRepository.existsById(userId.toString())).thenReturn(true);
        when(walletService.getWalletsByUserId(userId.toString())).thenReturn(List.of());

        // when
        userService.delete(userId.toString());

        // then
        verify(userRepository).existsById(userId.toString());
        verify(userRepository).deleteById(eq(userId.toString()), any(PartitionKey.class));
        verify(walletService).getWalletsByUserId(userId.toString());
        verify(walletService).removeUserFromWallets(eq(userId.toString()), any());
    }
}