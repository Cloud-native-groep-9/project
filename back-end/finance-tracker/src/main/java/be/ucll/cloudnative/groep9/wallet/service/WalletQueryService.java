package be.ucll.cloudnative.groep9.wallet.service;

import be.ucll.cloudnative.groep9.config.CacheConfig;
import be.ucll.cloudnative.groep9.metrics.CosmosMetrics;
import be.ucll.cloudnative.groep9.transactions.dto.TransactionDto;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.service.UserService;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletDto;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WalletQueryService {
    private final WalletRepository walletRepository;
    private final UserService userService;
    private final TransactionService transactionService;

    public WalletQueryService(WalletRepository walletRepository, @Lazy UserService userService, @Lazy TransactionService transactionService) {
        this.walletRepository = walletRepository;
        this.userService = userService;
        this.transactionService = transactionService;
    }

    @Cacheable(value = CacheConfig.WALLET_DTO, key = "#walletId")
    public GetWalletDto loadWalletDto(String walletId) {
        CosmosMetrics.recordCall();
        final var wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new NotFoundException("Wallet not found: " + walletId));

        final List<String> userEmails = wallet.getUserIds().stream()
                .map(userService::getUserById)
                .map(user -> user.getEmail())
                .toList();

        final List<TransactionDto> transactions = wallet.getTransactionIds().stream()
                .map(transactionService::getById)
                .map(TransactionDto::from)
                .toList();

        final String ownerUserEmail = Optional.ofNullable(wallet.getOwnerUserId())
                .map(userService::getUserById)
                .map(User::getEmail)
                .orElse(null);

        return new GetWalletDto(wallet.getId(), wallet.getName(), wallet.getBudget(), wallet.getBalance(), userEmails, transactions, ownerUserEmail);
    }
}
