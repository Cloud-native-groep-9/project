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
            System.out.println("Cleaning database...");
            clean();

            System.out.println("Initializing data...");

            // USERS (zonder wallets)
            final var user1 = new User(
                    "Roel",
                    "roel@cloudnative.be",
                    passwordEncoder.encode("password123"));

            final var user2 = new User(
                    "Sander",
                    "sander@cloudnative.be",
                    passwordEncoder.encode("secure456"));

            final var demoUser = new User(
                    "Demo",
                    "demo@example.com",
                    passwordEncoder.encode("demo123"));

            userRepository.saveAll(List.of(user1, user2, demoUser));

            // WALLETS (zonder users)
            final var primaryWallet = new Wallet("Main Savings");
            primaryWallet.setBudget(new BigDecimal("500.00"));
            primaryWallet.setBalance(new BigDecimal("5000.00"));

            final var investmentWallet = new Wallet("Market Investments");
            investmentWallet.setBudget(new BigDecimal("1200.00"));
            investmentWallet.setBalance(new BigDecimal("2400.00"));

            walletRepository.saveAll(List.of(primaryWallet, investmentWallet));

            // KOPPELING VIA IDs
            primaryWallet.setUserIds(List.of(user1.getId(), user2.getId()));
            investmentWallet.setUserIds(List.of(user1.getId()));

            user1.setWalletIds(List.of(primaryWallet.getId(), investmentWallet.getId()));
            user2.setWalletIds(List.of(primaryWallet.getId()));

            // opnieuw opslaan met links
            walletRepository.saveAll(List.of(primaryWallet, investmentWallet));
            userRepository.saveAll(List.of(user1, user2));

            // TRANSACTIONS (ook ID-based!)
            final var transaction1 = new Transaction(
                    new BigDecimal("150.00"),
                    "Standard Purchase",
                    Category.OTHER,
                    List.of(primaryWallet.getId()));

            final var transaction2 = new Transaction(
                    new BigDecimal("300.00"),
                    "Stock Dividend",
                    Category.OTHER,
                    List.of(primaryWallet.getId(), investmentWallet.getId()));

            transactionRepository.saveAll(List.of(transaction1, transaction2));

            // koppel transactions (optioneel maar correct design)
            primaryWallet.setTransactionIds(List.of(transaction1.getId(), transaction2.getId()));
            investmentWallet.setTransactionIds(List.of(transaction2.getId()));

            walletRepository.saveAll(List.of(primaryWallet, investmentWallet));

            System.out.println("Initialization complete");

        } catch (Exception e) {
            System.err.println("Could not connect to MongoDB. Ensure it is running on localhost:27017");
            e.printStackTrace();
        }
    }
}