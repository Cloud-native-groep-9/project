package be.ucll.cloudnative.groep9.transactions.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;

import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;

@Repository
public interface TransactionRepository extends CosmosRepository<Transaction, String> {
    List<Transaction> findAll();

    List<Transaction> findByWalletIdsContaining(String walletId);

    List<Transaction> findByWalletIdsContainingAny(List<Wallet> wallets);
}