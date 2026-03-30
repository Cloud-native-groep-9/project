package be.ucll.cloudnative.groep9.user.repository;

import java.util.List;
import java.util.Optional;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;

@Repository
public interface UserRepository extends MongoRepository<User, UserId> {
    List<User> findByName(String name);
    Optional<User> findByEmail(String email);
    Optional<User> findById(UserId id);

    boolean existsByEmail(String email);
}