package be.ucll.cloudnative.groep9.transaction.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.validation.DomainValidationException;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;

public class TransactionTest {
    private Transaction t;
    private WalletId w1;
    private WalletId w2;

    @BeforeEach
    void init() {
        w1 = new WalletId(UUID.randomUUID());
        w2 = new WalletId(UUID.randomUUID());
        t = new Transaction(new BigDecimal("25.50"), "Lunch", Category.EATING_OUT,
                List.of(w1.toString(), w2.toString()));
    }

    @Test
    void given_valid_transaction_when_requested_then_correct_info_gets_shown() {
        // then
        assertThat(t.getAmount()).isEqualByComparingTo("25.50");
        assertThat(t.getDescription()).isEqualTo("Lunch");
        assertThat(t.getCategory()).isEqualTo(Category.EATING_OUT);
        assertThat(t.getWalletIds()).containsExactly(w1.toString(), w2.toString());
        assertThat(t.getId()).isNotNull();
        assertThat(t.getTransactionDate()).isNotNull();
    }

    @Test
    void given_valid_transaction_when_updated_then_new_info_gets_shown() {
        // given + when
        t.setAmount(new BigDecimal("100.00"));
        t.setDescription("Dinner");
        t.setCategory(Category.RENT);

        // then
        assertThat(t.getAmount()).isEqualByComparingTo("100.00");
        assertThat(t.getDescription()).isEqualTo("Dinner");
        assertThat(t.getCategory()).isEqualTo(Category.RENT);
    }

    @Test
    void given_null_amount_when_created_or_updated_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> new Transaction(null, "Lunch", Category.EATING_OUT, List.of(w1.toString())))
                .isInstanceOf(DomainValidationException.class).hasMessage("Amount cannot be null");
        assertThatThrownBy(() -> t.setAmount(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("Amount cannot be null");
    }

    @Test
    void given_blank_description_when_created_or_updated_then_allowed() {
        // given
        Transaction created = new Transaction(
                new BigDecimal("10"),
                " ",
                Category.EATING_OUT,
                List.of(w1.toString()));

        // when
        assertThat(created.getDescription()).isEqualTo(" ");
        t.setDescription(" ");

        // then
        assertThat(t.getDescription()).isEqualTo(" ");
    }

    @Test
    void given_null_description_when_created_or_updated_then_allowed() {
        // given + when
        t.setDescription(null);

        // then
        assertThat(t.getDescription()).isNull();
    }

    @Test
    void given_null_category_when_created_or_updated_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> new Transaction(new BigDecimal("10"), "Lunch", null, List.of(w1.toString())))
                .isInstanceOf(DomainValidationException.class).hasMessage("Category is required");
        assertThatThrownBy(() -> t.setCategory(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("Category is required");
    }

    @Test
    void given_wallets_when_assigned_then_transaction_contains_them() {
        // then
        assertThat(t.getWalletIds()).containsExactly(w1.toString(), w2.toString());
    }

    @Test
    void given_walletIds_list_is_null_when_set_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> t.setWalletIds(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("WalletIds list cannot be null");
    }

    @Test
    void given_walletId_when_added_then_transaction_contains_it() {
        // given
        WalletId walletId = new WalletId(UUID.randomUUID());

        // when
        t.addWalletId(walletId.toString());

        // then
        assertThat(t.getWalletIds()).contains(walletId.toString());
    }

    @Test
    void given_null_walletId_when_added_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> t.addWalletId(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("WalletId cannot be null");
    }

    @Test
    void given_existing_walletId_when_removed_then_transaction_no_longer_contains_it() {
        // given + when
        t.removeWalletId(w1.toString());

        // then
        assertThat(t.getWalletIds()).doesNotContain(w1.toString());
    }

    @Test
    void given_non_existing_walletId_when_removed_then_exception_is_thrown() {
        // given
        WalletId walletId = new WalletId(UUID.randomUUID());

        // when + then
        assertThatThrownBy(() -> t.removeWalletId(walletId.toString())).isInstanceOf(DomainValidationException.class)
                .hasMessage("WalletId is not associated with this transaction");
    }

    @Test
    void given_null_walletId_when_removed_then_exception_is_thrown() {
        // then
        assertThatThrownBy(() -> t.removeWalletId(null)).isInstanceOf(DomainValidationException.class)
                .hasMessage("WalletId cannot be null");
    }

    @Test
    void given_get_walletIds_when_modified_then_original_list_is_immutable() {
        // then
        assertThatThrownBy(() -> t.getWalletIds().add(new WalletId(UUID.randomUUID()).toString()))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}