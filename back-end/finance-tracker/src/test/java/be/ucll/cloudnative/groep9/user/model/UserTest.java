package be.ucll.cloudnative.groep9.user.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import be.ucll.cloudnative.groep9.validation.DomainValidationException;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;

public class UserTest {
    private User u;
    private WalletId w1;
    private WalletId w2;
    private WalletId walletId;

    @BeforeEach
    void init() {
        w1 = new WalletId(UUID.randomUUID());
        w2 = new WalletId(UUID.randomUUID());
        walletId = new WalletId(UUID.randomUUID());
        u = new User("Raf", "raf@cloudnative.com", "@Raf1234567", List.of(w1.toString(), w2.toString()));
    }

    @Test
    void given_valid_user_when_requested_then_correct_info_gets_shown() {
        // then
        assertThat(u.getName()).isEqualTo("Raf");
        assertThat(u.getEmail()).isEqualTo("raf@cloudnative.com");
        assertThat(u.getPassword()).isEqualTo("@Raf1234567");
    }

    @Test
    void given_valid_user_when_updated_then_new_info_gets_shown() {
        // given + when
        u.setName("Robin");
        u.setEmail("robin@cloudnative.com");
        u.setPassword("@Robin1234567");

        // then
        assertThat(u.getName()).isEqualTo("Robin");
        assertThat(u.getEmail()).isEqualTo("robin@cloudnative.com");
        assertThat(u.getPassword()).isEqualTo("@Robin1234567");
    }

    @Test
    void given_null_or_blank_name_when_set_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> new User(null, "raf@cloudnative.com", "@Raf1234567"))
                .isInstanceOf(DomainValidationException.class).hasMessage("Name cannot be null or empty");
        assertThatThrownBy(() -> new User(" ", "raf@cloudnative.com", "@Raf1234567"))
                .isInstanceOf(DomainValidationException.class).hasMessage("Name cannot be null or empty");
    }

    @Test
    void given_null_or_blank_email_when_set_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> new User("Raf", null, "@Raf1234567")).isInstanceOf(DomainValidationException.class)
                .hasMessage("Email cannot be null or empty");
        assertThatThrownBy(() -> new User("Raf", " ", "@Raf1234567")).isInstanceOf(DomainValidationException.class)
                .hasMessage("Email cannot be null or empty");
    }

    @Test
    void given_null_or_blank_password_when_set_then_exception_is_thrown() {
        assertThatThrownBy(() -> new User("Raf", "@Raf1234567", null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("Password cannot be null or empty");
        assertThatThrownBy(() -> new User("Raf", "@Raf1234567", "")).isInstanceOf(DomainValidationException.class)
                .hasMessage("Password cannot be null or empty");
    }

    @Test
    void given_wallets_when_assigned_then_user_contains_them() {
        // then
        assertThat(u.getWalletIds()).containsExactly(w1.toString(), w2.toString());
    }

    @Test
    void given_wallet_list_is_null_when_set_then_exception_thrown() {
        // then
        assertThatThrownBy(() -> u.setWalletIds(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("WalletIds list cannot be null");
    }

    @Test
    void given_walletId_when_added_then_present_in_user() {
        // given
        u.addWalletId(walletId.toString());

        // then
        assertThat(u.getWalletIds()).contains(walletId.toString());
    }

    @Test
    void given_null_walletId_when_added_then_exception_thrown() {
        // then
        assertThatThrownBy(() -> u.addWalletId(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("WalletId cannot be null");
    }

    @Test
    void given_existing_walletId_when_removed_then_not_in_list_anymore() {
        // given
        u.addWalletId(walletId.toString());
        u.removeWalletId(walletId.toString());

        // then
        assertThat(u.getWalletIds()).doesNotContain(walletId.toString());
    }

    @Test
    void given_nonexistent_walletId_when_removed_then_exception_thrown() {
        // then
        assertThatThrownBy(() -> u.removeWalletId(walletId.toString())).isInstanceOf(DomainValidationException.class)
                .hasMessage("WalletId is not associated with this user");
    }

    @Test
    void given_null_walletId_when_removed_then_exception_thrown() {
        // then
        assertThatThrownBy(() -> u.removeWalletId(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("WalletId cannot be null");
    }

    @Test
    void walletIds_list_should_be_immutable_from_getter() {
        // given
        u.addWalletId(walletId.toString());
        List<String> retrieved = u.getWalletIds();

        // then
        assertThatThrownBy(() -> retrieved.add(new WalletId(UUID.randomUUID()).toString()))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}