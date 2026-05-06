package be.ucll.cloudnative.groep9.wallet.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import com.azure.cosmos.models.PartitionKey;

import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.user.service.UserService;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WalletService walletService;

    @Mock
    private TransactionService transactionService;

    @Mock
    private UserService userService;

    private Wallet wallet;

    private Authentication authentication;
    private User owner;

    @BeforeEach
    void init() {
        wallet = new Wallet("Main wallet");
        authentication = mock(Authentication.class);
        owner = new User("Owner", "owner@cloudnative.com", "pw");
    }

    @Test
    void given_wallet_with_users_and_transactions_when_delete_then_all_relations_removed() {
        // given
        final var walletId = wallet.getId();
        final var userEmail = owner.getEmail();
        final var ownerId = owner.getId();

        final var user = new User("Raf", "raf@cloudnative.com", "@Raf1234567", List.of(walletId));
        final var transaction = new Transaction(new BigDecimal("25.50"), "Lunch", Category.EATING_OUT,
                List.of(walletId));

        wallet.setOwnerUserId(ownerId);
        wallet.setUserIds(List.of(user.getId()));
        wallet.setTransactionIds(List.of(transaction.getId()));

        when(authentication.getName()).thenReturn(userEmail);
        when(userService.getUserByEmail(userEmail)).thenReturn(owner);
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(userService.getUsersByWalletId(walletId)).thenReturn(List.of(user));
        when(transactionService.getTransactionsByWalletId(walletId)).thenReturn(List.of(transaction));

        // when
        final var response = walletService.delete(walletId, authentication);

        // then
        assertThat(response.message()).isEqualTo("Wallet deleted successfully");
        verify(userService).removeWalletFromUsers(walletId, List.of(user));
        verify(transactionService).removeTransactions(List.of(transaction));
        verify(walletRepository).deleteById(eq(walletId), any(PartitionKey.class));
    }

    @Test
    void given_wallet_with_only_users_when_delete_then_only_user_relations_removed() {
        // given
        final var walletId = wallet.getId();
        final var userEmail = owner.getEmail();
        final var ownerId = owner.getId();

        final var user = new User("Raf", "raf@cloudnative.com", "@Raf1234567", List.of(walletId));

        wallet.setUserIds(List.of(user.getId()));
        wallet.setTransactionIds(List.of());
        wallet.setOwnerUserId(ownerId);

        // Stubs
        when(authentication.getName()).thenReturn(userEmail);
        when(userService.getUserByEmail(userEmail)).thenReturn(owner);
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(userService.getUsersByWalletId(walletId)).thenReturn(List.of(user));
        when(transactionService.getTransactionsByWalletId(walletId)).thenReturn(List.of());
        // when
        final var response = walletService.delete(walletId, authentication);

        // then
        assertThat(response.message()).isEqualTo("Wallet deleted successfully");
        verify(userService).removeWalletFromUsers(walletId, List.of(user));
        verify(transactionService).removeTransactions(List.of());
        verify(walletRepository).deleteById(eq(walletId), any(PartitionKey.class));
    }

    @Test
    void given_wallet_with_only_transactions_when_delete_then_only_transaction_relations_removed() {
        // given
        final var walletId = wallet.getId();
        final var userEmail = owner.getEmail();
        final var ownerId = owner.getId();

        final var transaction = new Transaction(
                new BigDecimal("25.50"),
                "Lunch",
                Category.EATING_OUT,
                List.of(walletId));

        wallet.setUserIds(List.of());
        wallet.setTransactionIds(List.of(transaction.getId()));
        wallet.setOwnerUserId(ownerId);

        // Stubs
        when(authentication.getName()).thenReturn(userEmail);
        when(userService.getUserByEmail(userEmail)).thenReturn(owner);
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(userService.getUsersByWalletId(walletId)).thenReturn(List.of());
        when(transactionService.getTransactionsByWalletId(walletId)).thenReturn(List.of(transaction));

        // when
        final var response = walletService.delete(walletId, authentication);

        // then
        assertThat(response.message()).isEqualTo("Wallet deleted successfully");
        verify(userService).removeWalletFromUsers(walletId, List.of());
        verify(transactionService).removeTransactions(List.of(transaction));
        verify(walletRepository).deleteById(eq(walletId), any(PartitionKey.class));
    }

    @Test
    void given_wallet_with_no_relations_when_delete_then_only_wallet_deleted() {
        // given
        final var walletId = wallet.getId();
        final var userEmail = owner.getEmail();
        final var ownerId = owner.getId();

        wallet.setUserIds(List.of());
        wallet.setTransactionIds(List.of());
        wallet.setOwnerUserId(ownerId);

        // Stubs
        when(authentication.getName()).thenReturn(userEmail);
        when(userService.getUserByEmail(userEmail)).thenReturn(owner);
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(userService.getUsersByWalletId(walletId)).thenReturn(List.of());
        when(transactionService.getTransactionsByWalletId(walletId)).thenReturn(List.of());

        // when
        final var response = walletService.delete(walletId, authentication);

        // then
        assertThat(response.message()).isEqualTo("Wallet deleted successfully");
        verify(userService).removeWalletFromUsers(walletId, List.of());
        verify(transactionService).removeTransactions(List.of());
        verify(walletRepository).deleteById(eq(walletId), any(PartitionKey.class));
    }

    @Test
    void given_non_existing_walletId_when_delete_then_exception_is_thrown() {
        // given
        final var walletId = "non-existing-id";
        wallet.setOwnerUserId(owner.getId());
        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

        // then
        assertThatThrownBy(() -> walletService.delete(walletId, authentication))
                .isInstanceOf(NotFoundException.class);
        verify(walletRepository).findById(walletId);
        verifyNoInteractions(userService);
    }

    @Test
    void given_valid_wallet_when_createWallet_then_wallet_is_saved() {
        // given
        final var dto = new CreateWalletDto("Main wallet", new BigDecimal("500"), new BigDecimal("5000"));
        final var authentication = mock(Authentication.class);
        final var user = new User("Raf", "raf@cloudnative.com", "@Raf1234567");

        when(authentication.getName()).thenReturn("raf@cloudnative.com");
        when(userService.getUserByEmail("raf@cloudnative.com")).thenReturn(user);
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        final var createdWallet = walletService.createWallet(dto, authentication);

        // then
        assertThat(createdWallet.getName()).isEqualTo("Main wallet");
        assertThat(createdWallet.getBudget()).isEqualTo(new BigDecimal("500"));
        assertThat(createdWallet.getBalance()).isEqualTo(new BigDecimal("5000"));
        assertThat(user.getWalletIds()).contains(createdWallet.getId());
        verify(userService).save(user);
    }

    @Test
    void given_existing_walletId_when_getWalletById_then_wallet_is_returned() {
        // given + when
        final var walletId = wallet.getId();
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        final var foundWallet = walletService.getWalletById(walletId);

        // then
        assertThat(foundWallet).isEqualTo(wallet);
        verify(walletRepository).findById(walletId);
    }

    @Test
    void given_non_existing_walletId_when_getWalletById_then_exception_is_thrown() {
        // given + when
        final var walletId = "non-existing-id";
        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

        // then
        assertThatThrownBy(() -> walletService.getWalletById(walletId)).isInstanceOf(NotFoundException.class)
                .hasMessage("Wallet not found: " + walletId);
        verify(walletRepository).findById(walletId);
    }

    @Test
    void given_existing_name_when_getWalletByName_then_wallet_is_returned() {
        // given + when
        when(walletRepository.findByName("Main wallet")).thenReturn(Optional.of(wallet));
        final var foundWallet = walletService.getWalletByName("Main wallet");

        // then
        assertThat(foundWallet).isEqualTo(wallet);
        verify(walletRepository).findByName("Main wallet");
    }

    @Test
    void given_non_existing_name_when_getWalletByName_then_exception_is_thrown() {
        // given + when
        when(walletRepository.findByName("Main wallet")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> walletService.getWalletByName("Main wallet"))
                .isInstanceOf(NotFoundException.class).hasMessage("Wallet not found: Main wallet");

        // then
        verify(walletRepository).findByName("Main wallet");
    }

    @Test
    void given_existing_wallet_and_member_user_when_changeBudget_then_budget_is_updated_and_saved() {
        // given
        final var walletId = wallet.getId();
        final var userEmail = owner.getEmail();
        final var userId = owner.getId();

        wallet.addUserId(userId);
        when(userService.getUserById(userId)).thenReturn(owner);

        when(authentication.getName()).thenReturn(userEmail);
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(i -> i.getArgument(0));

        // when
        final var updatedWallet = walletService.changeBudget(walletId, new BigDecimal("250.75"), authentication);

        // then
        assertThat(updatedWallet.getBudget()).isEqualByComparingTo("250.75");
        verify(walletRepository).save(wallet);
    }

    @Test
    void given_user_not_connected_to_wallet_when_changeBudget_then_exception_is_thrown() {
        // given
        final var walletId = wallet.getId();
        final var strangerEmail = "stranger@cloudnative.com";
        final var ownerId = owner.getId();

        wallet.addUserId(ownerId);
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(userService.getUserById(ownerId)).thenReturn(owner);
        when(authentication.getName()).thenReturn(strangerEmail);

        // when + then
        assertThatThrownBy(() -> walletService.changeBudget(walletId, new BigDecimal("500.00"), authentication))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Only users connected to this wallet can change the budget.");

        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    void given_non_existing_wallet_when_changeBudget_then_exception_is_thrown() {
        // given + when
        final var walletId = "non-existing-id";
        final var authentication = mock(Authentication.class);

        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> walletService.changeBudget(walletId, new BigDecimal("250.75"), authentication))
                .isInstanceOf(NotFoundException.class).hasMessage("Wallet not found: " +
                        walletId);

        // then
        verify(walletRepository).findById(walletId);
    }
}