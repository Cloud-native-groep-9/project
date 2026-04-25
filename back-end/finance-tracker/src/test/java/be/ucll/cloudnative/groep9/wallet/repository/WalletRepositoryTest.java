package be.ucll.cloudnative.groep9.wallet.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.azure.cosmos.models.PartitionKey;

import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;

@SpringBootTest
public class WalletRepositoryTest {

    private final WalletRepository walletRepository;

    private Wallet w1;
    private Wallet w2;

    @Autowired
    public WalletRepositoryTest(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @BeforeEach
    private void setup() {
        walletRepository.deleteAll();

        w1 = new Wallet("Raf Wallet");
        w2 = new Wallet("Robin Wallet");

        walletRepository.saveAll(List.of(w1, w2));
    }

    @Test
    void given_wallets_when_findAll_then_all_wallets_are_returned() {
        // given + when
        final var wallets = walletRepository.findAll();

        // then
        assertThat(wallets).hasSize(2);
        assertThat(wallets).extracting(Wallet::getName).containsExactlyInAnyOrder("Raf Wallet", "Robin Wallet");
    }

    @Test
    void given_walletId_when_findById_then_wallet_is_returned() {
        // given + when
        final var optFoundWallet = walletRepository.findById(w1.getId());

        // then
        assertThat(optFoundWallet).isPresent();
        assertThat(optFoundWallet.get().getName()).isEqualTo("Raf Wallet");
    }

    @Test
    void given_new_wallet_when_save_then_wallet_is_persisted() {
        // given
        final var newWallet = new Wallet("Roel Wallet");

        // when
        final var savedWallet = walletRepository.save(newWallet);

        // then
        assertThat(savedWallet.getId()).isNotNull();
        assertThat(walletRepository.findById(savedWallet.getId())).isPresent();
        assertThat(walletRepository.findAll()).hasSize(3);
    }

    @Test
    void given_existing_wallet_when_updated_then_changes_are_persisted() {
        // given
        w1.setName("Updated Wallet");

        // when
        walletRepository.save(w1);

        // then
        assertThat(walletRepository.findById(w1.getId()))
                .isPresent()
                .get()
                .extracting(Wallet::getName)
                .isEqualTo("Updated Wallet");
    }

    @Test
    void given_existing_wallet_when_deleteById_then_wallet_is_removed() {
        // given + when
        walletRepository.deleteById(w2.getId(), new PartitionKey(w2.getId()));

        // then
        assertThat(walletRepository.findById(w2.getId())).isEmpty();
        assertThat(walletRepository.findAll()).hasSize(1);
    }

    @Test
    void given_non_existing_walletId_when_findById_then_empty_optional_is_returned() {
        // given + when
        final var randomId = new WalletId(UUID.randomUUID()).toString();
        final var optFoundWallet = walletRepository.findById(randomId);

        // then
        assertThat(optFoundWallet).isEmpty();
    }
}