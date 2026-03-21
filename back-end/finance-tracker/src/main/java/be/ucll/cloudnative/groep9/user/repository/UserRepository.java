package be.ucll.cloudnative.groep9.user.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;

@Repository
public interface UserRepository extends MongoRepository<User, UserId> {

}
