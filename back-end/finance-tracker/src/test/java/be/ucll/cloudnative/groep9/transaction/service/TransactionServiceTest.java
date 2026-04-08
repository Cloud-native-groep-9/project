package be.ucll.cloudnative.groep9.transaction.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import be.ucll.cloudnative.groep9.transactions.dto.TransactionInput;
import be.ucll.cloudnative.groep9.transactions.dto.TransactionResponse;
import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import be.ucll.cloudnative.groep9.validation.BusinessException;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Mock
    private WalletService walletService;

    @Mock
    private WalletRepository walletRepository;

    @Captor
    private ArgumentCaptor<Transaction> transactionCaptor;

    private Transaction transaction;
    private TransactionId transactionId;
    private WalletId w1;
    private WalletId w2;
    private TransactionInput createInput;
    private TransactionInput updateInput;

    @BeforeEach
    void init() {
        w1 = new WalletId(UUID.randomUUID());
        w2 = new WalletId(UUID.randomUUID());

        transaction = new Transaction(
                new BigDecimal("25.50"),
                "Lunch",
                Category.EATING_OUT,
                List.of(w1, w2));

        transactionId = transaction.getId();

        createInput = new TransactionInput(
                new BigDecimal("25.50"),
                "Lunch",
                Category.EATING_OUT,
                List.of(w1, w2),
                null);

        updateInput = new TransactionInput(
                new BigDecimal("99.99"),
                "Updated lunch",
                Category.GROCERIES,
                List.of(w1),
                transactionId);
    }

    @Test
    void given_transactions_in_repository_when_getAll_then_all_transactions_are_returned() {
        // given
        Transaction transaction2 = new Transaction(
                new BigDecimal("10.00"),
                "Bus",
                Category.TRANSPORT,
                List.of(w1));

        // when
        when(transactionRepository.findAll()).thenReturn(List.of(transaction, transaction2));
        List<Transaction> result = transactionService.getAll();

        // then
        assertThat(result).containsExactly(transaction, transaction2);
        verify(transactionRepository).findAll();
    }

    @Test
    void given_existing_transactionId_when_getById_then_transaction_is_returned() {
        // given + when
        when(transactionRepository.findById(transactionId)).thenReturn(Optional.of(transaction));
        Transaction result = transactionService.getById(transactionId);

        // then
        assertThat(result).isEqualTo(transaction);
        verify(transactionRepository).findById(transactionId);
    }

    @Test
    void given_non_existing_transactionId_when_getById_then_not_found_exception_is_thrown() {
        // given + when
        when(transactionRepository.findById(transactionId)).thenReturn(Optional.empty());

        // then
        assertThatThrownBy(() -> transactionService.getById(transactionId)).isInstanceOf(NotFoundException.class)
                .hasMessage("Transaction not found");
        verify(transactionRepository).findById(transactionId);
    }

    @Test
    void given_valid_input_when_create_then_transaction_is_created_and_saved() {
        // given + when
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(walletRepository.findById(any(WalletId.class))).thenReturn(Optional.of(new Wallet("Wallet"))); 
        Transaction result = transactionService.create(createInput);

        // then
        assertThat(result.getAmount()).isEqualByComparingTo("25.50");
        assertThat(result.getDescription()).isEqualTo("Lunch");
        assertThat(result.getCategory()).isEqualTo(Category.EATING_OUT);
        assertThat(result.getWalletIds()).containsExactly(w1, w2);
        verify(transactionRepository).save(transactionCaptor.capture());
        Transaction savedTransaction = transactionCaptor.getValue();
        assertThat(savedTransaction.getAmount()).isEqualByComparingTo("25.50");
        assertThat(savedTransaction.getDescription()).isEqualTo("Lunch");
        assertThat(savedTransaction.getCategory()).isEqualTo(Category.EATING_OUT);
        assertThat(savedTransaction.getWalletIds()).containsExactly(w1, w2);
        verify(walletRepository, times(2)).findById(any(WalletId.class));
    }

    @Test
    void given_update_input_without_id_when_update_then_business_exception_is_thrown() {
        // givem + when
        TransactionInput invalidInput = new TransactionInput(
                new BigDecimal("50.00"),
                "Updated",
                Category.GROCERIES,
                List.of(w1),
                null);

        // then
        assertThatThrownBy(() -> transactionService.update(invalidInput)).isInstanceOf(BusinessException.class)
                .hasMessage("Transaction ID is required for update");
        verify(transactionRepository, never()).findById(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void given_non_existing_transaction_when_update_then_not_found_exception_is_thrown() {
        // given + when
        when(transactionRepository.findById(transactionId)).thenReturn(Optional.empty());

        // then
        assertThatThrownBy(() -> transactionService.update(updateInput)).isInstanceOf(NotFoundException.class)
                .hasMessage("Transaction not found");
        verify(transactionRepository).findById(transactionId);
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void given_existing_transaction_when_update_then_transaction_is_updated_and_saved() {
        // given + when
        when(transactionRepository.findById(transactionId)).thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Transaction result = transactionService.update(updateInput);

        // then
        assertThat(result.getAmount()).isEqualByComparingTo("99.99");
        assertThat(result.getDescription()).isEqualTo("Updated lunch");
        assertThat(result.getCategory()).isEqualTo(Category.GROCERIES);
        assertThat(result.getWalletIds()).containsExactly(w1);
        verify(transactionRepository).findById(transactionId);
        verify(transactionRepository).save(transactionCaptor.capture());
        Transaction savedTransaction = transactionCaptor.getValue();
        assertThat(savedTransaction.getAmount()).isEqualByComparingTo("99.99");
        assertThat(savedTransaction.getDescription()).isEqualTo("Updated lunch");
        assertThat(savedTransaction.getCategory()).isEqualTo(Category.GROCERIES);
        assertThat(savedTransaction.getWalletIds()).containsExactly(w1);
    }

    void given_existing_transactionId_when_delete_then_transaction_is_deleted_and_response_is_returned() {
        // given
        when(transactionRepository.existsById(transactionId)).thenReturn(true);
        // Voorkom NPE: laat de mock een lege lijst teruggeven
        when(walletService.getWalletsByTransactionId(transactionId)).thenReturn(List.of());

        // when
        TransactionResponse response = transactionService.delete(transactionId);

        // then
        assertThat(response.message()).isEqualTo("Transaction deleted successfully");
        assertThat(response.transactionId()).isEqualTo(transactionId.toString());

        verify(transactionRepository).existsById(transactionId);
        verify(transactionRepository).deleteById(transactionId);
        // Verifieer ook dat de walletService is aangeroepen
        verify(walletService).removeTransactionFromWallets(eq(transactionId), any());
    }

    @Test
    void given_non_existing_transactionId_when_delete_then_not_found_exception_is_thrown() {
        // given = when
        when(transactionRepository.existsById(transactionId)).thenReturn(false);

        // then
        assertThatThrownBy(() -> transactionService.delete(transactionId)).isInstanceOf(NotFoundException.class)
                .hasMessage("Transaction not found");
        verify(transactionRepository).existsById(transactionId);
        verify(transactionRepository, never()).deleteById(any());
    }
}