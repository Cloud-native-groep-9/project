package be.ucll.cloudnative.groep9.wallet.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.user.service.UserService;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.dto.WalletResponse;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import jakarta.validation.Valid;

@Service
@Validated
public class WalletService {

    private final TransactionService transactionService;
    private final UserService userService;
    private final WalletRepository walletRepository;

    public WalletService(
            @Lazy TransactionService transactionService,
            @Lazy UserService userService,
            WalletRepository walletRepository) {
        this.transactionService = transactionService;
        this.userService = userService;
        this.walletRepository = walletRepository;
    }

    public Wallet createWallet(@Valid Wallet wallet) {
        return walletRepository.save(wallet);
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
