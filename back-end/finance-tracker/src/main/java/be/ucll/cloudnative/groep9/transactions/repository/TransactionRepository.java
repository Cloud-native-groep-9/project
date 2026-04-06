package be.ucll.cloudnative.groep9.transactions.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, TransactionId> {
    List<Transaction> findByWalletIdsContaining(WalletId walletId);
}