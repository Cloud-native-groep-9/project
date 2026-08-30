package be.ucll.cloudnative.groep9.transactions.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import be.ucll.cloudnative.groep9.metrics.CosmosMetrics;
import be.ucll.cloudnative.groep9.wallet.service.WalletCacheEvictor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.azure.cosmos.models.PartitionKey;

import be.ucll.cloudnative.groep9.transactions.dto.TransactionInput;
import be.ucll.cloudnative.groep9.transactions.dto.TransactionResponse;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.validation.BusinessException;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;
import jakarta.validation.Valid;

@Service
@Validated
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final WalletService walletService;
    private final WalletCacheEvictor walletCacheEvictor;

    public TransactionService(
            TransactionRepository transactionRepository, WalletRepository walletRepository,
            @Lazy WalletService walletService, WalletCacheEvictor walletCacheEvictor) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
        this.walletService = walletService;
        this.walletCacheEvictor = walletCacheEvictor;
    }

    public List<Transaction> getAll() {
        return transactionRepository.findAll();
    }

    public Transaction getById(String id) {
        CosmosMetrics.recordCall();
        return transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction not found"));
    }

    public Transaction create(@Valid TransactionInput input) {
        final var transaction = new Transaction(
                input.amount(),
                input.description(),
                input.category(),
                input.walletIds());

        CosmosMetrics.recordCall();
        final var savedTransaction = transactionRepository.save(transaction);

        for (var walletId : input.walletIds()) {
            CosmosMetrics.recordCall();
            final var wallet = walletRepository.findById(walletId)
                    .orElseThrow(() -> new NotFoundException("Wallet not found"));

            wallet.addTransactionId(savedTransaction.getId());
            wallet.addBalance(transaction.getAmount());
            CosmosMetrics.recordCall();
            walletRepository.save(wallet);
        }
        walletCacheEvictor.evictAll(input.walletIds());

        return savedTransaction;
    }

    public Transaction update(@Valid TransactionInput input) {
        if (input.id() == null)
            throw new BusinessException("Transaction ID is required for update");

        final var transaction = transactionRepository.findById(input.id())
                .orElseThrow(() -> new NotFoundException("Transaction not found"));

        final var affectedWalletIds = new LinkedHashSet<>(transaction.getWalletIds());

        transaction.setAmount(input.amount());
        transaction.setDescription(input.description());
        transaction.setCategory(input.category());

        if (input.walletIds() != null) {
            transaction.setWalletIds(input.walletIds());
            affectedWalletIds.addAll(input.walletIds());
        }

        final var saved = transactionRepository.save(transaction);
        walletCacheEvictor.evictAll(affectedWalletIds);

        return saved;
    }

    private void deleteById(String id) {
        transactionRepository.deleteById(id, new PartitionKey(id));
    }

    @Transactional
    public TransactionResponse delete(String id) {
        final var transaction = getById(id);
        final var transactionId = transaction.getId();

        final var wallets = walletService.getWalletsByTransactionId(transactionId);

        walletService.removeTransactionFromWallets(transactionId, wallets);

        deleteById(transactionId);

        return new TransactionResponse(
                "Transaction deleted successfully",
                transactionId);
    }

    public List<Transaction> getTransactionsByWalletId(String walletId) {
        return transactionRepository.findAll().stream()
                .filter(transaction -> transaction.getWalletIds().contains(walletId))
                .toList();
    }

    public List<Transaction> getTransactionsByWallets(List<Wallet> wallets) {
        return wallets.stream()
                .flatMap(wallet -> wallet.getTransactionIds().stream())
                .map(transactionRepository::findById)
                .flatMap(Optional::stream)
                .toList();
    }

    public TransactionResponse removeWalletFromTransactions(String walletId, List<Transaction> transactions) {
        final var amount = transactions.size();

        transactions.forEach(transaction -> transaction.removeWalletId(walletId));
        transactionRepository.saveAll(transactions);

        return new TransactionResponse(
                "Removed [" + amount + "] transaction(s) successfully.",
                walletId);
    }

    public TransactionResponse removeTransactions(List<Transaction> transactions) {
        final var amount = transactions.size();

        transactionRepository.deleteAll(transactions);

        return new TransactionResponse(
                "Removed [" + amount + "] transaction(s) successfully.",
                null);
    }
}