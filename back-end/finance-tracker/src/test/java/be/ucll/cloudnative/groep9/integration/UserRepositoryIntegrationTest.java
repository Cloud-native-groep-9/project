package be.ucll.cloudnative.groep9.integration;

import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UserRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    private User user1;
    private User user2;
    private UserId userId1;
    private UserId userId2;
    private WalletId w1;
    private WalletId w2;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();

        w1 = new WalletId(UUID.randomUUID());
        w2 = new WalletId(UUID.randomUUID());

        user1 = new User("Raf", "raf@cloudnative.com", "@Raf1234567", List.of(w1));
        user2 = new User("Robin", "robin@cloudnative.com", "@Robin1234567", List.of(w2));

        user1 = userRepository.save(user1);
        user2 = userRepository.save(user2);

        userId1 = user1.getId();
        userId2 = user2.getId();
    }

    @Test
    void given_users_when_findAll_then_all_users_are_returned() {
        //given + when
        List<User> users = userRepository.findAll();

        //then
        assertThat(users).hasSize(2);
        assertThat(users).extracting(User::getName).containsExactlyInAnyOrder("Raf", "Robin");
    }

    @Test
    void given_userId_when_findById_then_user_is_returned() {
        //given + when
        java.util.Optional<User> foundUser = userRepository.findById(userId1);

        //then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isEqualTo("Raf");
        assertThat(foundUser.get().getEmail()).isEqualTo("raf@cloudnative.com");
    }

    @Test
    void given_name_when_findByName_then_matching_users_are_returned() {
        //given + when
        List<User> users = userRepository.findByName("Raf");

        //then
        assertThat(users).hasSize(1);
    }

    @Test
    void given_email_when_findByEmail_then_user_is_returned() {
        //given + when
        java.util.Optional<User> foundUser = userRepository.findByEmail("robin@cloudnative.com");

        //then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isEqualTo("Robin");
    }

    @Test
    void given_new_user_when_save_then_user_is_persisted() {
        //given
        User newUser = new User("Alice", "alice@cloudnative.com", "@Alice1234567", List.of(w1, w2));

        //when
        User savedUser = userRepository.save(newUser);

        //then
        assertThat(savedUser.getId()).isNotNull();
        assertThat(userRepository.findById(savedUser.getId())).isPresent();
        assertThat(userRepository.findAll()).hasSize(3);
    }

    @Test
    void given_existing_user_when_deleteById_then_user_is_removed() {
        //given + when
        userRepository.deleteById(userId1);

        //then
        assertThat(userRepository.findById(userId1)).isEmpty();
        assertThat(userRepository.findAll()).hasSize(1);
    }

    @Test
    void given_non_existing_email_when_findByEmail_then_empty_optional_is_returned() {
        //given + when
        java.util.Optional<User> foundUser = userRepository.findByEmail("missing@cloudnative.com");

        //then
        assertThat(foundUser).isEmpty();
    }
}
