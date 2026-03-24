package be.ucll.cloudnative.groep9.wallet.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import jakarta.validation.Valid;

@Service
@Validated
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public Wallet createWallet(@Valid Wallet wallet) {
        return walletRepository.save(wallet);
    }

    public void deleteWalletById(WalletId id) {
        if (!walletRepository.existsById(id)) {
            throw new NotFoundException("Wallet not found: " + id);
        }
        walletRepository.deleteById(id);
    }

    public Wallet getWalletById(WalletId id) {
        return walletRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found: " + id));
    }

    public Wallet getWalletByName(String name) {
        return walletRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found: " + name));
    }

    public Wallet changeBudget(WalletId id, BigDecimal budget) {
        Wallet wallet = getWalletById(id);
        wallet.setBudget(budget);
        walletRepository.save(wallet);
        return wallet;
    }

}
