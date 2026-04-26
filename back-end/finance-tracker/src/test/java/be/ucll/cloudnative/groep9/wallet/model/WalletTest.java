package be.ucll.cloudnative.groep9.wallet.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.validation.DomainValidationException;

public class WalletTest {

    private final String u1 = new UserId(UUID.randomUUID()).toString();
    private final String u2 = new UserId(UUID.randomUUID()).toString();

    private final String t1 = new TransactionId(UUID.randomUUID()).toString();
    private final String t2 = new TransactionId(UUID.randomUUID()).toString();

    private Wallet w;

    @BeforeEach
    private void init() {
        w = new Wallet("Main wallet");
    }

    @Test
    void given_valid_wallet_when_requested_then_correct_info_gets_shown() {
        // then
        assertThat(w.getName()).isEqualTo("Main wallet");
        assertThat(w.getBudget()).isEqualTo(BigDecimal.ZERO);
        assertThat(w.getUserIds()).isEmpty();
        assertThat(w.getTransactionIds()).isEmpty();
        assertThat(w.getId()).isNotNull();
    }

    @Test
    void given_valid_wallet_when_updated_then_new_info_gets_shown() {
        // given + when
        w.setName("Savings");
        w.setBudget(new BigDecimal("150.50"));

        // then
        assertThat(w.getName()).isEqualTo("Savings");
        assertThat(w.getBudget()).isEqualByComparingTo("150.50");
    }

    @Test
    void given_null_or_blank_name_when_created_or_updated_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> new Wallet(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("Name cannot be null or empty");
        assertThatThrownBy(() -> new Wallet("")).isInstanceOf(DomainValidationException.class)
                .hasMessage("Name cannot be null or empty");
        assertThatThrownBy(() -> w.setName(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("Name cannot be null or empty");
        assertThatThrownBy(() -> w.setName("")).isInstanceOf(DomainValidationException.class)
                .hasMessage("Name cannot be null or empty");
    }

    @Test
    void given_null_or_negative_budget_when_updated_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> w.setBudget(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("Budget cannot be null");
        assertThatThrownBy(() -> w.setBudget(new BigDecimal("-1"))).isInstanceOf(DomainValidationException.class)
                .hasMessage("Budget cannot be negative");
    }

    @Test
    void given_userIds_when_assigned_then_wallet_contains_them() {
        // given + when
        w.setUserIds(List.of(u1, u2));

        // then
        assertThat(w.getUserIds()).containsExactly(u1, u2);
    }

    @Test
    void given_userIds_list_is_null_when_set_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> w.setUserIds(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("UserIds list cannot be null");
    }

    @Test
    void given_userId_when_added_then_wallet_contains_it() {
        // given + when
        w.addUserId(u1);

        // then
        assertThat(w.getUserIds()).contains(u1);
    }

    @Test
    void given_null_userId_when_added_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> w.addUserId(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("UserId cannot be null");
    }

    @Test
    void given_existing_userId_when_removed_then_wallet_no_longer_contains_it() {
        // given + when
        w.addUserId(u1);
        w.removeUserId(u1);

        // then
        assertThat(w.getUserIds()).doesNotContain(u1);
    }

    @Test
    void given_non_existing_userId_when_removed_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> w.removeUserId(u1)).isInstanceOf(DomainValidationException.class)
                .hasMessage("UserId is not associated with this wallet");
    }

    @Test
    void given_null_userId_when_removed_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> w.removeUserId(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("UserId cannot be null");
    }

    @Test
    void given_transactionIds_when_assigned_then_wallet_contains_them() {
        // given + when
        w.setTransactionIds(List.of(t1, t2));

        // then
        assertThat(w.getTransactionIds()).containsExactly(t1, t2);
    }

    @Test
    void given_transactionIds_list_is_null_when_set_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> w.setTransactionIds(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("TransactionIds list cannot be null");
    }

    @Test
    void given_transactionId_when_added_then_wallet_contains_it() {
        // given + when
        w.addTransactionId(t1);

        // then
        assertThat(w.getTransactionIds()).contains(t1);
    }

    @Test
    void given_null_transactionId_when_added_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> w.addTransactionId(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("TransactionId cannot be null");
    }

    @Test
    void given_existing_transactionId_when_removed_then_wallet_no_longer_contains_it() {
        // given + when
        w.addTransactionId(t1);
        w.removeTransactionId(t1);

        // then
        assertThat(w.getTransactionIds()).doesNotContain(t1);
    }

    @Test
    void given_non_existing_transactionId_when_removed_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> w.removeTransactionId(t1)).isInstanceOf(DomainValidationException.class)
                .hasMessage("TransactionId is not associated with this wallet");
    }

    @Test
    void given_null_transactionId_when_removed_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> w.removeTransactionId(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("TransactionId cannot be null");
    }

    @Test
    void given_lists_returned_by_getters_when_modified_then_original_lists_remain_unchanged() {
        // given + when
        w.addUserId(u1);
        w.addTransactionId(t1);

        // then
        assertThatThrownBy(() -> w.getUserIds().add(u1))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> w.getTransactionIds().add(t1))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
