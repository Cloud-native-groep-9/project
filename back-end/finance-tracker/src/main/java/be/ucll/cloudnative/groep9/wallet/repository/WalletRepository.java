package be.ucll.cloudnative.groep9.wallet.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;

import be.ucll.cloudnative.groep9.wallet.model.Wallet;

@Repository
public interface WalletRepository extends CosmosRepository<Wallet, String> {
    List<Wallet> findAll();

    Optional<Wallet> findByName(String name);

    List<Wallet> findByTransactionIdsContaining(String transactionId);

    List<Wallet> findByUserIdsContaining(String userId);
}