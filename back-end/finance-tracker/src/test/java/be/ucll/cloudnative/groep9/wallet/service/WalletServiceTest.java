package be.ucll.cloudnative.groep9.wallet.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;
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

    @BeforeEach
    void init() {
        walletRepository.deleteAll();
        wallet = new Wallet("Main wallet");
        walletRepository.save(wallet);
    }

    @Test
    void given_valid_wallet_when_createWallet_then_wallet_is_saved() {
        // given
        final var dto = new CreateWalletDto("Main wallet", new BigDecimal("500"), new BigDecimal("5000"));
        final var authentication = mock(Authentication.class);
        final var user = new User("Raf", "raf@cloudnative", "1234");

        when(authentication.getName()).thenReturn("raf@cloudnative");
        when(userRepository.findByEmail("raf@cloudnative")).thenReturn(Optional.of(user));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        final var createdWallet = walletService.createWallet(dto, authentication);

        // then
        assertThat(createdWallet.getName()).isEqualTo("Main wallet");
        assertThat(createdWallet.getBudget()).isEqualTo(new BigDecimal("500"));
        assertThat(createdWallet.getBalance()).isEqualTo(new BigDecimal("5000"));
    }

    @Test
    void given_existing_walletId_when_deleteWalletById_then_wallet_and_links_are_deleted() {
        // given
        final var walletId = wallet.getId();
        final var userId = new UserId().toString();
        final var transactionId = new TransactionId().toString();

        wallet.setUserIds(List.of(userId));
        wallet.setTransactionIds(List.of(transactionId));

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.existsById(walletId)).thenReturn(true);

        when(userService.getUsersByWalletId(walletId)).thenReturn(List.of());
        when(transactionService.getTransactionsByWalletId(walletId)).thenReturn(List.of());

        // when
        final var response = walletService.delete(walletId);

        // then
        assertThat(response.message()).isEqualTo("Wallet deleted successfully");
        verify(walletRepository).deleteById(eq(walletId), any(PartitionKey.class));

        verify(userService).deleteUsers(userId);
        verify(transactionService).deleteTransactions(transactionId);

        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> walletService.getWalletById(walletId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void given_non_existing_walletId_when_deleteWalletById_then_not_found_exception_is_thrown() {
        // given + when
        final var walletId = "non-existing-id";
        when(walletRepository.existsById(walletId)).thenReturn(false);

        // then
        assertThatThrownBy(() -> walletService.delete(walletId)).isInstanceOf(NotFoundException.class)
                .hasMessage("Wallet not found");
        verify(walletRepository).existsById(walletId);
        verify(walletRepository, never()).deleteById(any());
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
    void given_existing_wallet_and_new_budget_when_changeBudget_then_budget_is_updated_and_saved() {
        // given + when
        final var walletId = wallet.getId();
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        final var updatedWallet = walletService.changeBudget(walletId, new BigDecimal("250.75"));

        // then
        assertThat(updatedWallet.getBudget()).isEqualByComparingTo("250.75");
        verify(walletRepository).findById(walletId);
    }

    @Test
    void given_non_existing_wallet_when_changeBudget_then_exception_is_thrown() {
        // given + when
        final var walletId = "non-existing-id";
        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> walletService.changeBudget(walletId, new BigDecimal("250.75")))
                .isInstanceOf(NotFoundException.class).hasMessage("Wallet not found: " +
                        walletId);

        // then
        verify(walletRepository).findById(walletId);
    }
}