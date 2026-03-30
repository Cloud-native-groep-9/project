package be.ucll.cloudnative.groep9.integration;

import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class WalletRepositoryIntegrationTest {

    @Autowired
    private WalletRepository walletRepository;

    private Wallet wallet1;
    private Wallet wallet2;
    private WalletId walletId1;
    private WalletId walletId2;

    @BeforeEach
    void setup() {
        walletRepository.deleteAll();

        wallet1 = new Wallet("Raf Wallet");
        wallet2 = new Wallet("Robin Wallet");

        wallet1 = walletRepository.save(wallet1);
        wallet2 = walletRepository.save(wallet2);

        walletId1 = wallet1.getId();
        walletId2 = wallet2.getId();
    }

    @Test
    void given_wallets_when_findAll_then_all_wallets_are_returned() {
        // given + when
        List<Wallet> wallets = walletRepository.findAll();

        // then
        assertThat(wallets).hasSize(2);
        assertThat(wallets).extracting(Wallet::getName).containsExactlyInAnyOrder("Raf Wallet", "Robin Wallet");
    }

    @Test
    void given_walletId_when_findById_then_wallet_is_returned() {
        // given + when
        Optional<Wallet> foundWallet = walletRepository.findById(walletId1);

        // then
        assertThat(foundWallet).isPresent();
        assertThat(foundWallet.get().getName()).isEqualTo("Raf Wallet");
    }

    @Test
    void given_new_wallet_when_save_then_wallet_is_persisted() {
        // given
        Wallet newWallet = new Wallet("Roel Wallet");

        // when
        Wallet savedWallet = walletRepository.save(newWallet);

        // then
        assertThat(savedWallet.getId()).isNotNull();
        assertThat(walletRepository.findById(savedWallet.getId())).isPresent();
        assertThat(walletRepository.findAll()).hasSize(3);
    }

    @Test
    void given_existing_wallet_when_deleteById_then_wallet_is_removed() {
        // given + when
        walletRepository.deleteById(walletId1);

        // then
        assertThat(walletRepository.findById(walletId1)).isEmpty();
        assertThat(walletRepository.findAll()).hasSize(1);
    }

    @Test
    void given_non_existing_walletId_when_findById_then_empty_optional_is_returned() {
        // given + when
        Optional<Wallet> foundWallet = walletRepository.findById(new WalletId(UUID.randomUUID()));

        // then
        assertThat(foundWallet).isEmpty();
    }
}