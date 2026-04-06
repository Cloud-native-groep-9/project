package be.ucll.cloudnative.groep9.wallet.service;

import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.user.service.UserService;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.dto.WalletResponse;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;


@Service
@Validated
public class WalletService {

    @Lazy private final TransactionService transactionService;
    @Lazy private final UserService userService;
    private final UserRepository userRepository;
    @Autowired
    private WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository, UserRepository userRepository, UserService userService,
            TransactionService transactionService) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.transactionService = transactionService;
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

    public Wallet getWalletById(WalletId id) {
        return walletRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Wallet not found: " + id));
    }

    public Wallet getWalletByName(String name) {
        return walletRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Wallet not found: " + name));
    }

    public Wallet changeBudget(WalletId id, BigDecimal budget) {
        Wallet wallet = getWalletById(id);
        wallet.setBudget(budget);
        walletRepository.save(wallet);
        return wallet;
    }

    @Transactional
    public WalletResponse delete(WalletId id) {
        if (!walletRepository.existsById(id))
            throw new NotFoundException("Wallet not found");

        final var wallets = userService.getUsersByWalletId(id);
        final var transactions = transactionService.getTransactionsByWalletId(id);
        walletRepository.deleteById(id);

        userService.removeWalletFromUsers(id, wallets);
        transactionService.removeWalletFromTransactions(id, transactions);

        return new WalletResponse(
                "Wallet deleted successfully",
                id.toString());
    }

    public List<Wallet> getWalletsByTransactionId(TransactionId transactionId) {
        return walletRepository.findByTransactionIdsContaining(transactionId);
    }

    public WalletResponse removeTransactionFromWallets(TransactionId transactionId, List<Wallet> wallets) {
        final var amount = wallets.size();

        wallets.forEach(wallet -> wallet.removeTransactionId(transactionId));
        walletRepository.saveAll(wallets);

        return new WalletResponse(
                "Removed [" + amount + "] wallet(s) successfully.",
                transactionId.toString());
    }

    public List<Wallet> getWalletsByUserId(UserId userId) {
        return walletRepository.findByUserIdsContaining(userId);
    }

    public WalletResponse removeUserFromWallets(UserId userId, List<Wallet> wallets) {
        final var amount = wallets.size();

        wallets.forEach(wallet -> wallet.removeUserId(userId));
        walletRepository.saveAll(wallets);

        return new WalletResponse(
                "Removed [" + amount + "] wallet(s) successfully.",
                userId.toString());
    }
}
