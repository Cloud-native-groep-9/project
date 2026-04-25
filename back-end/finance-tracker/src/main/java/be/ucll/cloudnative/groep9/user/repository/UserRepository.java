package be.ucll.cloudnative.groep9.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;

import be.ucll.cloudnative.groep9.user.model.User;

@Repository
public interface UserRepository extends CosmosRepository<User, String> {
    List<User> findAll();

    List<User> findByName(String name);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByWalletIdsContaining(String walletId);
}