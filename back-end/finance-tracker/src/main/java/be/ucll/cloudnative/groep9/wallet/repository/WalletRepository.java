package be.ucll.cloudnative.groep9.wallet.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;

@Repository
public interface WalletRepository extends MongoRepository<Wallet, WalletId> {
    Optional<Wallet> findByName(String name);

    List<Wallet> findByTransactionIdsContaining(TransactionId transactionId);

    List<Wallet> findByUserIdsContaining(UserId userId);
}