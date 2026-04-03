package be.ucll.cloudnative.groep9.wallet.service;

import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private WalletService walletService;

    @Captor
    private ArgumentCaptor<Wallet> walletCaptor;

    private Wallet wallet;
    private WalletId walletId;

    @BeforeEach
    void init() {
        wallet = new Wallet("Main wallet");
        walletId = wallet.getId();
    }

    // @Test
    // void given_valid_wallet_when_createWallet_then_wallet_is_saved() {
    // //given + when
    // when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation ->
    // invocation.getArgument(0));
    // Wallet createdWallet = walletService.createWallet(wallet);

    // //then
    // assertThat(createdWallet).isEqualTo(wallet);
    // verify(walletRepository).save(walletCaptor.capture());
    // assertThat(walletCaptor.getValue()).isEqualTo(wallet);
    // }

    @Test
    void given_existing_walletId_when_deleteWalletById_then_wallet_is_deleted() {
        // given + when
        when(walletRepository.existsById(walletId)).thenReturn(true);
        walletService.deleteWalletById(walletId);

        // then
        verify(walletRepository).existsById(walletId);
        verify(walletRepository).deleteById(walletId);
    }

    @Test
    void given_non_existing_walletId_when_deleteWalletById_then_not_found_exception_is_thrown() {
        // given + when
        when(walletRepository.existsById(walletId)).thenReturn(false);

        // then
        assertThatThrownBy(() -> walletService.deleteWalletById(walletId)).isInstanceOf(NotFoundException.class)
                .hasMessage("Wallet not found: " + walletId);
        verify(walletRepository).existsById(walletId);
        verify(walletRepository, never()).deleteById(any());
    }

    @Test
    void given_existing_walletId_when_getWalletById_then_wallet_is_returned() {
        // given + when
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        Wallet foundWallet = walletService.getWalletById(walletId);

        // then
        assertThat(foundWallet).isEqualTo(wallet);
        verify(walletRepository).findById(walletId);
    }

    @Test
    void given_non_existing_walletId_when_getWalletById_then_exception_is_thrown() {
        // given + when
        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

        // then
        assertThatThrownBy(() -> walletService.getWalletById(walletId)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Wallet not found: " + walletId);
        verify(walletRepository).findById(walletId);
    }

    @Test
    void given_existing_name_when_getWalletByName_then_wallet_is_returned() {
        // given + when
        when(walletRepository.findByName("Main wallet")).thenReturn(Optional.of(wallet));
        Wallet foundWallet = walletService.getWalletByName("Main wallet");

        // then
        assertThat(foundWallet).isEqualTo(wallet);
        verify(walletRepository).findByName("Main wallet");
    }

    @Test
    void given_non_existing_name_when_getWalletByName_then_exception_is_thrown() {
        // given + when
        when(walletRepository.findByName("Main wallet")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> walletService.getWalletByName("Main wallet"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Wallet not found: Main wallet");

        // then
        verify(walletRepository).findByName("Main wallet");
    }

    @Test
    void given_existing_wallet_and_new_budget_when_changeBudget_then_budget_is_updated_and_saved() {
        // given + when
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Wallet updatedWallet = walletService.changeBudget(walletId, new BigDecimal("250.75"));

        // then
        assertThat(updatedWallet.getBudget()).isEqualByComparingTo("250.75");
        verify(walletRepository).findById(walletId);
        verify(walletRepository).save(walletCaptor.capture());
        assertThat(walletCaptor.getValue().getBudget()).isEqualByComparingTo("250.75");
    }

    @Test
    void given_non_existing_wallet_when_changeBudget_then_exception_is_thrown() {
        // given + when
        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> walletService.changeBudget(walletId, new BigDecimal("250.75")))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Wallet not found: " + walletId);

        // then
        verify(walletRepository).findById(walletId);
        verify(walletRepository, never()).save(any());
    }
}