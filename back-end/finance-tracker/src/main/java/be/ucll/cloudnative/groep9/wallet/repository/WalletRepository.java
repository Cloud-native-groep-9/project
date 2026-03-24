package be.ucll.cloudnative.groep9.wallet.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;

@Repository
public interface WalletRepository extends MongoRepository<Wallet, WalletId> {

    Wallet findByUserName();

    Optional<Wallet> findByName(String name);

}