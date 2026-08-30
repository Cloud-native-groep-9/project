package be.ucll.cloudnative.groep9.global;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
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
                        primaryWallet.addUserId(user1.getId());
                        primaryWallet.addUserId(user2.getId());
                        investmentWallet.addUserId(user1.getId());

                        user1.setWalletIds(List.of(primaryWallet.getId(), investmentWallet.getId()));
                        user2.setWalletIds(List.of(primaryWallet.getId()));

                        // opnieuw opslaan met links
                        walletRepository.saveAll(List.of(primaryWallet, investmentWallet));
                        userRepository.saveAll(List.of(user1, user2));

                        // TRANSACTIONS (ook ID-based!)
                        final var transaction1 = new Transaction(
                                        new BigDecimal("-150.00"),
                                        "Standard Purchase",
                                        Category.OTHER,
                                        List.of(primaryWallet.getId()));

                        final var transaction2 = new Transaction(
                                        new BigDecimal("300.00"),
                                        "Stock Dividend",
                                        Category.OTHER,
                                        List.of(primaryWallet.getId(), investmentWallet.getId()));

                        final var transaction3 = new Transaction(
                                        new BigDecimal("-150.00"),
                                        "Standard Purchase",
                                        Category.DEBT_PAYMENT,
                                        List.of(primaryWallet.getId()));

                        final var transaction4 = new Transaction(
                                        new BigDecimal("-150.00"),
                                        "Standard Purchase",
                                        Category.HEALTH,
                                        List.of(primaryWallet.getId()));

                        final var transaction5 = new Transaction(
                                        new BigDecimal("-45.50"),
                                        "Supermarket Groceries",
                                        Category.GROCERIES,
                                        List.of(primaryWallet.getId()));

                        final var transaction6 = new Transaction(
                                        new BigDecimal("-120.00"),
                                        "Monthly Internet Bill",
                                        Category.UTILITIES,
                                        List.of(primaryWallet.getId()));

                        final var transaction7 = new Transaction(
                                        new BigDecimal("1500.00"),
                                        "Salary Deposit",
                                        Category.SALARY,
                                        List.of(primaryWallet.getId()));

                        final var transaction8 = new Transaction(
                                        new BigDecimal("-35.99"),
                                        "Gas Station Fill-up",
                                        Category.TRANSPORT,
                                        List.of(primaryWallet.getId()));

                        final var transaction9 = new Transaction(
                                        new BigDecimal("-250.00"),
                                        "Monthly Rent Payment",
                                        Category.RENT,
                                        List.of(primaryWallet.getId()));

                        final var transaction10 = new Transaction(
                                        new BigDecimal("500.00"),
                                        "Freelance Project Payment",
                                        Category.SALARY,
                                        List.of(investmentWallet.getId()));

                        final var transaction11 = new Transaction(
                                        new BigDecimal("-25.00"),
                                        "Gym Membership",
                                        Category.HEALTH,
                                        List.of(primaryWallet.getId()));

                        final var transaction12 = new Transaction(
                                        new BigDecimal("-85.00"),
                                        "Restaurant Dinner",
                                        Category.ENTERTAINMENT,
                                        List.of(primaryWallet.getId()));

                        final var transaction13 = new Transaction(
                                        new BigDecimal("-150.00"),
                                        "Medical Checkup",
                                        Category.HEALTH,
                                        List.of(primaryWallet.getId()));

                        final var transaction14 = new Transaction(
                                        new BigDecimal("200.00"),
                                        "Bonus Payment",
                                        Category.SALARY,
                                        List.of(primaryWallet.getId()));

                        // Datum instellen (verspreid over afgelopen maanden)
                        transaction1.setTransactionDate(Instant.now().minus(Duration.ofDays(1)));
                        transaction2.setTransactionDate(Instant.now().minus(Duration.ofDays(2)));
                        transaction3.setTransactionDate(Instant.now().minus(Duration.ofDays(32)));
                        transaction4.setTransactionDate(Instant.now().minus(Duration.ofDays(62)));
                        transaction5.setTransactionDate(Instant.now().minus(Duration.ofDays(5)));
                        transaction6.setTransactionDate(Instant.now().minus(Duration.ofDays(10)));
                        transaction7.setTransactionDate(Instant.now().minus(Duration.ofDays(15)));
                        transaction8.setTransactionDate(Instant.now().minus(Duration.ofDays(8)));
                        transaction9.setTransactionDate(Instant.now().minus(Duration.ofDays(20)));
                        transaction10.setTransactionDate(Instant.now().minus(Duration.ofDays(25)));
                        transaction11.setTransactionDate(Instant.now().minus(Duration.ofDays(3)));
                        transaction12.setTransactionDate(Instant.now().minus(Duration.ofDays(12)));
                        transaction13.setTransactionDate(Instant.now().minus(Duration.ofDays(18)));
                        transaction14.setTransactionDate(Instant.now().minus(Duration.ofDays(7)));

                        transactionRepository.saveAll(List.of(transaction1, transaction2, transaction3, transaction4,
                                        transaction5, transaction6, transaction7, transaction8, transaction9,
                                        transaction10,
                                        transaction11, transaction12, transaction13, transaction14));

                        // koppel transactions (optioneel maar correct design)
                        primaryWallet.setTransactionIds(
                                        List.of(transaction1.getId(), transaction3.getId(), transaction4.getId(),
                                                        transaction5.getId(), transaction6.getId(),
                                                        transaction7.getId(), transaction8.getId(),
                                                        transaction9.getId(), transaction11.getId(),
                                                        transaction12.getId(), transaction13.getId(),
                                                        transaction14.getId()));
                        investmentWallet.setTransactionIds(List.of(transaction2.getId(), transaction10.getId()));

                        walletRepository.saveAll(List.of(primaryWallet, investmentWallet));

                        System.out.println("Initialization complete");

                } catch (Exception e) {
                        System.err.println("Could not connect to MongoDB. Ensure it is running on localhost:27017");
                        e.printStackTrace();
                }
        }
}