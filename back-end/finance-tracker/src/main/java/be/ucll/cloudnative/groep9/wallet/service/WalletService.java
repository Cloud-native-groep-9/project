package be.ucll.cloudnative.groep9.wallet.service;

import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

@Service
@Validated
public class WalletService {

    private final UserRepository userRepository;
    @Autowired
    private WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository, UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Wallet createWallet(CreateWalletDto dto, Jwt jwt) {
        String email = jwt.getSubject();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found for email: " + email));

        Wallet wallet = new Wallet(dto.name());
        wallet.setBudget(dto.budget());
        wallet.setBalance(dto.balance());

        wallet.addUserId(user.getId());

        Wallet savedWallet = walletRepository.save(wallet);

        user.addWalletId(savedWallet.getId());
        userRepository.save(user);

        return savedWallet;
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
