package be.ucll.cloudnative.groep9.transactions.service;

import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import be.ucll.cloudnative.groep9.transactions.dto.TransactionInput;
import be.ucll.cloudnative.groep9.transactions.dto.TransactionResponse;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.validation.BusinessException;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import jakarta.validation.Valid;

@Service
@Validated
public class TransactionService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(
            TransactionRepository transactionRepository, WalletRepository walletRepository) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
    }

    public List<Transaction> getAll() {
        return transactionRepository.findAll();
    }

    public Transaction getById(TransactionId id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction not found"));
    }

    public Transaction create(@Valid TransactionInput input) {
        final var transaction = new Transaction(
                input.amount(),
                input.description(),
                input.category(),
                input.walletIds());

        final var savedTransaction = transactionRepository.save(transaction);

        for (WalletId walletId : input.walletIds()) {
            Wallet wallet = walletRepository.findById(walletId)
                    .orElseThrow(() -> new NotFoundException("Wallet not found"));
            wallet.addTransactionId(savedTransaction.getId());
            walletRepository.save(wallet);
        }

        return savedTransaction;
    }

    public Transaction update(@Valid TransactionInput input) {
        if (input.id() == null)
            throw new BusinessException("Transaction ID is required for update");

        final var transaction = transactionRepository.findById(input.id())
                .orElseThrow(() -> new NotFoundException("Transaction not found"));

        transaction.setAmount(input.amount());
        transaction.setDescription(input.description());
        transaction.setCategory(input.category());
        transaction.setWalletIds(input.walletIds());

        return transactionRepository.save(transaction);
    }

    public TransactionResponse delete(TransactionId id) {
        if (!transactionRepository.existsById(id))
            throw new NotFoundException("Transaction not found");

        transactionRepository.deleteById(id);

        return new TransactionResponse(
                "Transaction deleted successfully",
                id.toString());
    }
}