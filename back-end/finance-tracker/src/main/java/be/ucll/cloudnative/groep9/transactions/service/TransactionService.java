package be.ucll.cloudnative.groep9.transactions.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import be.ucll.cloudnative.groep9.transactions.dto.TransactionDelete;
import be.ucll.cloudnative.groep9.transactions.dto.TransactionInput;
import be.ucll.cloudnative.groep9.transactions.dto.TransactionResponse;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.validation.BusinessException;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import jakarta.validation.Valid;

@Service
@Validated
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            WalletRepository walletRepository) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
    }

    public List<TransactionResponse> getAll() {
        return transactionRepository.findAll()
                .stream()
                .map(TransactionResponse::from)
                .toList();
    }

    public Transaction getById(TransactionId id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction not found"));
    }

    public Transaction create(@Valid TransactionInput input) {
        // TODO: replace with wallet service and throw error if non-existing wallet ID
        // is provided
        final var wallets = walletRepository.findAllById(input.walletIds());

        final var transaction = new Transaction(
                input.amount(),
                input.description(),
                input.category(),
                wallets);

        return transactionRepository.save(transaction);
    }

    public Transaction update(@Valid TransactionInput input) {
        if (input.id() == null)
            throw new BusinessException("Transaction ID is required for update");

        final var transaction = transactionRepository.findById(input.id())
                .orElseThrow(() -> new NotFoundException("Transaction not found"));

        transaction.setAmount(input.amount());
        transaction.setDescription(input.description());
        transaction.setCategory(input.category());

        if (input.walletIds() != null) {
            // TODO: wallet service
            final var wallets = walletRepository.findAllById(input.walletIds());
            transaction.setWallets(wallets);
        }

        return transactionRepository.save(transaction);
    }

    public TransactionDelete delete(TransactionId id) {
        if (!transactionRepository.existsById(id))
            throw new NotFoundException("Transaction not found");

        transactionRepository.deleteById(id);

        return new TransactionDelete(
                "Transaction deleted successfully",
                id.toString());
    }
}