package be.ucll.cloudnative.groep9.transactions.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.model.TransactionId;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, TransactionId> {

}
