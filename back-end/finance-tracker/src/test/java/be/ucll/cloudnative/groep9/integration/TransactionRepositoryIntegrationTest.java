package be.ucll.cloudnative.groep9.integration;

import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TransactionRepositoryIntegrationTest {

    @Autowired
    private TransactionRepository transactionRepository;

    private Transaction transaction1;
    private Transaction transaction2;
    private TransactionId transactionId1;
    private TransactionId transactionId2;
    private WalletId walletId1;
    private WalletId walletId2;

    @BeforeEach
    void setup() {
        transactionRepository.deleteAll();

        walletId1 = new WalletId(UUID.randomUUID());
        walletId2 = new WalletId(UUID.randomUUID());

        transaction1 = new Transaction(
                new BigDecimal("100.00"),
                "Groceries at Lidl",
                Category.GROCERIES,
                List.of(walletId1)
        );

        transaction2 = new Transaction(
                new BigDecimal("1200.00"),
                "Monthly rent",
                Category.RENT,
                List.of(walletId2)
        );

        transaction1 = transactionRepository.save(transaction1);
        transaction2 = transactionRepository.save(transaction2);
        transactionId1 = transaction1.getId();
        transactionId2 = transaction2.getId();
    }

    @Test
    void given_transactions_when_findAll_then_all_transactions_are_returned() {
        // given + when
        List<Transaction> transactions = transactionRepository.findAll();

        // then
        assertThat(transactions).hasSize(2);
        assertThat(transactions)
                .extracting(Transaction::getDescription)
                .containsExactlyInAnyOrder("Groceries at Lidl", "Monthly rent");
    }

    @Test
    void given_transactionId_when_findById_then_transaction_is_returned() {
        // given + when
        Optional<Transaction> foundTransaction = transactionRepository.findById(transactionId1);

        // then
        assertThat(foundTransaction).isPresent();
        assertThat(foundTransaction.get().getDescription()).isEqualTo("Groceries at Lidl");
        assertThat(foundTransaction.get().getAmount()).isEqualByComparingTo("100.00");
        assertThat(foundTransaction.get().getCategory()).isEqualTo(Category.GROCERIES);
    }

    @Test
    void given_new_transaction_when_save_then_transaction_is_persisted() {
        // given
        WalletId newWalletId = new WalletId(UUID.randomUUID());

        Transaction newTransaction = new Transaction(
                new BigDecimal("250.00"),
                "Shopping",
                Category.SHOPPING,
                List.of(newWalletId)
        );

        // when
        Transaction savedTransaction = transactionRepository.save(newTransaction);

        // then
        assertThat(savedTransaction.getId()).isNotNull();
        assertThat(transactionRepository.findById(savedTransaction.getId())).isPresent();
        assertThat(transactionRepository.findAll()).hasSize(3);
    }

    @Test
    void given_existing_transaction_when_deleteById_then_transaction_is_removed() {
        // given + when
        transactionRepository.deleteById(transactionId1);

        // then
        assertThat(transactionRepository.findById(transactionId1)).isEmpty();
        assertThat(transactionRepository.findAll()).hasSize(1);
    }

    @Test
    void given_non_existing_transactionId_when_findById_then_empty_optional_is_returned() {
        // given + when
        Optional<Transaction> foundTransaction =
                transactionRepository.findById(new TransactionId(UUID.randomUUID()));

        // then
        assertThat(foundTransaction).isEmpty();
    }
}