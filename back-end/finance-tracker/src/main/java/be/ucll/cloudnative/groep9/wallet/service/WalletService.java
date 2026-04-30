package be.ucll.cloudnative.groep9.wallet.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.azure.cosmos.models.PartitionKey;

import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.user.service.UserService;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.dto.WalletResponse;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

@Service
@Validated
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final TransactionService transactionService;

    public WalletService(WalletRepository walletRepository, UserRepository userRepository,
            @Lazy UserService userService,
            @Lazy TransactionService transactionService) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.transactionService = transactionService;
    }

    @Transactional
    public Wallet createWallet(CreateWalletDto dto, Authentication authentication) {
        final var email = authentication.getName();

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

    public Wallet getWalletById(String id) {
        return walletRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Wallet not found: " + id));
    }

    public Wallet getWalletByName(String name) {
        return walletRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Wallet not found: " + name));
    }

    public Wallet changeBudget(String id, BigDecimal budget) {
        Wallet wallet = getWalletById(id);
        wallet.setBudget(budget);
        walletRepository.save(wallet);
        return wallet;
    }

    @Transactional
    public WalletResponse delete(String id) {
        if (!walletRepository.existsById(id))
            throw new NotFoundException("Wallet not found");

        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Wallet not found"));

        List<User> users = wallet.getUserIds().stream()
                .map(userService::getUserById)
                .toList();

        List<Transaction> transactions = wallet.getTransactionIds().stream()
                .map(transactionId -> {
                    try {
                        return transactionService.getTransactionById(transactionId);
                    } catch (Exception e) {
                        throw new RuntimeException(e.getMessage());
                    }
                })
                .toList();

        transactions.forEach(transaction -> transactionService.delete(transaction.getId()));

        userService.removeWalletFromUsers(id, users);
        transactionService.removeWalletFromTransactions(id, transactions);

        walletRepository.deleteById(id, new PartitionKey(id));

        return new WalletResponse(
                "Wallet deleted successfully",
                id.toString());
    }

    public List<Wallet> getWalletsByTransactionId(String transactionId) {
        return walletRepository.findByTransactionIdsContaining(transactionId);
    }

    public WalletResponse removeTransactionFromWallets(String transactionId, List<Wallet> wallets) {
        final var amount = wallets.size();

        wallets.forEach(wallet -> wallet.removeTransactionId(transactionId));
        walletRepository.saveAll(wallets);

        return new WalletResponse(
                "Removed [" + amount + "] wallet(s) successfully.",
                transactionId.toString());
    }

    public List<Wallet> getWalletsByUserId(String userId) {
        return walletRepository.findByUserIdsContaining(userId);
    }

    public WalletResponse removeUserFromWallets(String userId, List<Wallet> wallets) {
        final var amount = wallets.size();

        wallets.forEach(wallet -> wallet.removeUserId(userId));
        walletRepository.saveAll(wallets);

        return new WalletResponse(
                "Removed [" + amount + "] wallet(s) successfully.",
                userId.toString());
    }

    public Wallet addUserToWallet(WalletId walletId, String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        if (user == null) {
            throw new NotFoundException("User does not exist");
        }
        Wallet wallet = walletRepository.findById(walletId.toString())
                .orElseThrow(() -> new NotFoundException("Wallet does not exist"));

        wallet.addUserId(user.getId());
        return walletRepository.save(wallet);
    }
}