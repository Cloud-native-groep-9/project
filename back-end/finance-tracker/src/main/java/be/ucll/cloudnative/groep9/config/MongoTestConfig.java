package be.ucll.cloudnative.groep9.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

@Configuration
public class MongoTestConfig {

    @Bean
    CommandLineRunner testDatabaseConnection(
            final TransactionRepository transRepo,
            final UserRepository userRepo,
            final WalletRepository walletRepo) {
        return args -> {
            try {
                System.out.println("Cleaning database...");
                transRepo.deleteAll();
                userRepo.deleteAll();
                walletRepo.deleteAll();

                System.out.println("Initializing data...");

                final var primaryWallet = new Wallet("Main Savings");
                primaryWallet.setBudget(500.0f);

                final var investmentWallet = new Wallet("Market Investments");
                investmentWallet.setBudget(1200.0f);

                final var user1 = new User("Roel", "roel@cloudnative.be", "password123");
                final var user2 = new User("Sander", "sander@cloudnative.be", "secure456");

                user1.setWallets(new ArrayList<>(List.of(primaryWallet, investmentWallet)));
                user2.setWallets(new ArrayList<>(List.of(primaryWallet)));

                primaryWallet.setUsers(new ArrayList<>(List.of(user1, user2)));
                investmentWallet.setUsers(new ArrayList<>(List.of(user1)));

                walletRepo.saveAll(List.of(primaryWallet, investmentWallet));
                userRepo.saveAll(List.of(user1, user2));

                final var transaction1 = new Transaction(150.0f, "Standard Purchase", Category.OTHER,
                        new ArrayList<>(List.of(primaryWallet)));
                final var transaction2 = new Transaction(300.0f, "Stock Dividend", Category.OTHER,
                        new ArrayList<>(List.of(primaryWallet, investmentWallet)));

                transRepo.saveAll(List.of(transaction1, transaction2));

                System.out.println("Initialization complete.");

            } catch (final Exception e) {
                System.err.println("Error: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
}