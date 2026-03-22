package be.ucll.cloudnative.groep9.global;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import jakarta.annotation.PostConstruct;

@Component
public class DbInitializer {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public DbInitializer(
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            TransactionRepository transactionRepository,
            WalletRepository walletRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
    }

    void clean() {
        userRepository.deleteAll();
        transactionRepository.deleteAll();
        walletRepository.deleteAll();
    }

    @PostConstruct
    public void init() {
        try {
            userRepository.count();

            System.out.println("Cleaning database...");
            clean();

            System.out.println("Initializing data...");

            final var primaryWallet = new Wallet("Main Savings");
            primaryWallet.setBudget(new BigDecimal("500.00"));

            final var investmentWallet = new Wallet("Market Investments");
            investmentWallet.setBudget(new BigDecimal("1200.00"));

            final var user1 = new User(
                    "Roel",
                    "roel@cloudnative.be",
                    passwordEncoder.encode("password123"));

            final var user2 = new User(
                    "Sander",
                    "sander@cloudnative.be",
                    passwordEncoder.encode("secure456"));

            user1.setWallets(List.of(primaryWallet, investmentWallet));
            user2.setWallets(List.of(primaryWallet));

            primaryWallet.setUsers(List.of(user1, user2));
            investmentWallet.setUsers(List.of(user1));

            walletRepository.saveAll(List.of(primaryWallet, investmentWallet));
            userRepository.saveAll(List.of(user1, user2));

            final var transaction1 = new Transaction(
                    new BigDecimal("150.00"),
                    "Standard Purchase",
                    Category.OTHER,
                    List.of(primaryWallet));

            final var transaction2 = new Transaction(
                    new BigDecimal("300.00"),
                    "Stock Dividend",
                    Category.OTHER,
                    List.of(primaryWallet, investmentWallet));

            transactionRepository.saveAll(List.of(transaction1, transaction2));

            System.out.println("Initialization complete");

        } catch (Exception e) {
            System.err.println("Could not connect to MongoDB. Ensure it is running on localhost:27017");
        }
    }
}