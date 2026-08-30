package be.ucll.cloudnative.groep9.wallet.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import be.ucll.cloudnative.groep9.metrics.CosmosMetrics;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.azure.cosmos.models.PartitionKey;

import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.service.UserService;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletDto;
import be.ucll.cloudnative.groep9.wallet.dto.WalletResponse;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

@Service
@Validated
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserService userService;
    private final TransactionService transactionService;
    private final WalletQueryService walletQueryService;
    private final WalletCacheEvictor walletCacheEvictor;

    public WalletService(WalletRepository walletRepository,
                         @Lazy UserService userService,
                         @Lazy TransactionService transactionService, WalletQueryService walletQueryService, WalletCacheEvictor walletCacheEvictor) {
        this.walletRepository = walletRepository;
        this.userService = userService;
        this.transactionService = transactionService;
        this.walletQueryService = walletQueryService;
        this.walletCacheEvictor = walletCacheEvictor;
    }

    public GetWalletDto getWalletDtoById(String walletId, Authentication authentication) {
        final var dto = walletQueryService.loadWalletDto(walletId);

        if (!dto.userEmails().contains(authentication.getName())) {
            throw new RuntimeException("Only users connected to this wallet can view the wallet details.");
        }
        return dto;
    }

    public Wallet getWalletById(String walletId) {
        CosmosMetrics.recordCall();
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new NotFoundException("Wallet not found: " + walletId));
    }

    public Wallet getWalletByName(String name) {
        return walletRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Wallet not found: " + name));
    }

    @Transactional
    public Wallet changeBudget(String id, BigDecimal budget, Authentication authentication) {
        final var wallet = getWalletById(id);
        List<String> userEmails = wallet.getUserIds().stream()
                .map(userService::getUserById)
                .map(User::getEmail)
                .toList();
        if (!userEmails.contains(authentication.getName())) {
            throw new RuntimeException("Only users connected to this wallet can change the budget.");
        }
        wallet.setBudget(budget);
        final var saved = walletRepository.save(wallet);
        walletCacheEvictor.evict(id);
        return saved;
    }

    @Transactional
    public Wallet addUserToWallet(String walletId, String userEmail) {
        final var user = userService.getUserByEmail(userEmail);
        final var wallet = getWalletById(walletId);
        wallet.addUserId(user.getId());
        final var saved = walletRepository.save(wallet);
        walletCacheEvictor.evict(walletId);
        return saved;
    }

    @Transactional
    public Wallet createWallet(CreateWalletDto dto, Authentication authentication) {
        final var email = authentication.getName();
        final var user = userService.getUserByEmail(email);

        final var wallet = new Wallet(dto.name());

        wallet.setBudget(dto.budget());
        wallet.setBalance(dto.balance());

        wallet.addUserId(user.getId());
        user.addWalletId(wallet.getId());

        userService.save(user);
        return walletRepository.save(wallet);
    }

    private void deleteById(String id) {
        walletRepository.deleteById(id, new PartitionKey(id));
    }

    @Transactional
    public WalletResponse delete(String id, Authentication authentication) {
        final var wallet = getWalletById(id);
        final User user = userService.getUserByEmail(authentication.getName());

        if (!wallet.getOwnerUserId().equals(user.getId())) {
            throw new RuntimeException("You have to be wallet owner to delete this wallet.");
        }

        final var walletId = wallet.getId();

        final var users = userService.getUsersByWalletId(walletId);
        final var transactions = transactionService.getTransactionsByWalletId(walletId);

        userService.removeWalletFromUsers(walletId, users);
        transactionService.removeTransactions(transactions);

        deleteById(walletId);
        walletCacheEvictor.evict(walletId);

        return new WalletResponse(
                "Wallet deleted successfully",
                walletId);
    }

    @Transactional
    public WalletResponse leave(String walletId, Authentication authentication) {
        Wallet wallet = getWalletById(walletId);

        User user = userService.getUserByEmail(authentication.getName());

        wallet.removeUserId(user.getId());
        walletRepository.save(wallet);
        walletCacheEvictor.evict(walletId);

        return new WalletResponse(
                "User left wallet successfully",
                walletId);
    }

    @Transactional
    public WalletResponse kickUserFromWallet(String walletId, String userEmail, Authentication authentication) {
        User owner = userService.getUserByEmail(authentication.getName());
        User kickUser = userService.getUserByEmail(userEmail);
        Wallet wallet = getWalletById(walletId);
        if (!owner.getId().equals(wallet.getOwnerUserId())) {
            throw new RuntimeException("Only the wallet owner can kick other users from this wallet.");
        }

        wallet.removeUserId(kickUser.getId());

        walletRepository.save(wallet);
        walletCacheEvictor.evict(walletId);
        return new WalletResponse(
                "User successfully kicked from this wallet",
                walletId);
    }

    public void handleWalletOnUserDelete(Wallet wallet, String userId) {
        wallet.removeUserId(userId);

        if (wallet.getUserIds().isEmpty()) {
            final var transactions = transactionService.getTransactionsByWalletId(wallet.getId());
            transactionService.removeTransactions(transactions);
            deleteById(wallet.getId());
            walletCacheEvictor.evict(wallet.getId());
        } else {
            removeUserFromWallets(userId, List.of(wallet));
        }
    }

    public List<Wallet> getWalletsByUserId(String userId) {
        CosmosMetrics.recordCall();
        return walletRepository.findAll().stream()
                .filter(wallet -> wallet.getUserIds().contains(userId))
                .toList();
    }

    public List<Wallet> getWalletsByTransactionId(String transactionId) {
        return walletRepository.findAll().stream()
                .filter(wallet -> wallet.getTransactionIds().contains(transactionId))
                .toList();
    }

    public WalletResponse removeTransactionFromWallets(String transactionId, List<Wallet> wallets) {
        final var amount = wallets.size();

        wallets.forEach(wallet -> wallet.removeTransactionId(transactionId));
        walletRepository.saveAll(wallets);
        walletCacheEvictor.evictAll(wallets.stream().map(Wallet::getId).toList());

        return new WalletResponse(
                "Removed [" + amount + "] wallet(s) successfully.",
                transactionId);
    }

    public WalletResponse removeUserFromWallets(String userId, List<Wallet> wallets) {
        final var amount = wallets.size();

        wallets.forEach(wallet -> wallet.removeUserId(userId));
        walletRepository.saveAll(wallets);
        walletCacheEvictor.evictAll(wallets.stream().map(Wallet::getId).toList());
        return new WalletResponse(
                "Removed [" + amount + "] wallet(s) successfully.",
                userId);
    }
}