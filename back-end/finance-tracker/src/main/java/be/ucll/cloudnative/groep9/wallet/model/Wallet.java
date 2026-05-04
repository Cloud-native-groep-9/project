package be.ucll.cloudnative.groep9.wallet.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;

import be.ucll.cloudnative.groep9.validation.BusinessException;
import be.ucll.cloudnative.groep9.validation.DomainValidationException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Container(containerName = "wallets")
public final class Wallet {

    @Id
    @PartitionKey
    private String id;

    @NotNull(message = "Name cannot be null.")
    private String name;

    @NotNull(message = "Budget is required.")
    @PositiveOrZero(message = "Budget cannot be negative.")
    private BigDecimal budget;

    @NotNull(message = "Balance cannot be null.")
    private BigDecimal balance;

    private List<String> userIds = new ArrayList<>();
    private List<String> transactionIds = new ArrayList<>();

    private String ownerUserId;

    public Wallet() {
    }

    /**
     * Creates a new wallet.
     *
     * This constructor is used when creating a wallet in the application.
     * It initializes the wallet with a default budget of 0.
     *
     * @param name the name of the wallet (must not be null or empty)
     * @throws DomainValidationException if the name is invalid
     */
    public Wallet(String name) {
        this.id = new WalletId().toString();

        setName(name);
        setBalance(BigDecimal.ZERO);
        setBudget(BigDecimal.ZERO);
    }

    /**
     * Constructor used by the persistence layer.
     *
     * This constructor is intended exclusively for MongoDB to rehydrate a
     * {@link Wallet} from the database. It should not be used directly in
     * application code.
     *
     * @param id     the wallet identifier
     * @param name   the wallet name
     * @param budget the wallet budget
     * @param users  the users associated with this wallet
     */
    @PersistenceCreator
    Wallet(String id, String name, BigDecimal budget, List<String> userIds, List<String> transactionIds,
            BigDecimal balance, String ownerUserId) {
        this.id = id;

        setName(name);
        setBudget(budget);
        setUserIds(userIds);
        setTransactionIds(transactionIds);
        setBalance(balance);
        setOwnerUserId(ownerUserId);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public List<String> getUserIds() {
        return Collections.unmodifiableList(userIds);
    }

    public List<String> getTransactionIds() {
        return Collections.unmodifiableList(transactionIds);
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void addBalance(BigDecimal amount) {
        if (amount == null) {
            throw new BusinessException("Amount cannot be null.");
        }
        this.balance = this.balance.add(amount);
    }

    /**
     * Updates the name of this wallet.
     *
     * @param name the new name (must not be null or empty)
     * @throws DomainValidationException if the name is invalid
     */
    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new DomainValidationException("Name cannot be null or empty");

        this.name = name;
    }

    /**
     * Updates the budget of this wallet.
     *
     * @param budget the new budget (must not be negative)
     * @throws DomainValidationException if the budget is invalid
     */
    public void setBudget(BigDecimal budget) {
        if (budget == null)
            throw new DomainValidationException("Budget cannot be null");
        if (budget.compareTo(BigDecimal.ZERO) < 0)
            throw new DomainValidationException("Budget cannot be negative");

        this.budget = budget;
    }

    /**
     * Replaces the user IDs associated with this wallet.
     *
     * @param userIds the new list of user IDs
     * @throws DomainValidationException if the list is null or contains null values
     */
    public void setUserIds(List<String> userIds) {
        if (userIds == null)
            throw new DomainValidationException("UserIds list cannot be null");

        if (userIds.stream().anyMatch(Objects::isNull))
            throw new DomainValidationException("UserIds list cannot contain null values");

        this.userIds.clear();
        this.userIds.addAll(userIds);
    }

    /**
     * Adds a user ID to this wallet.
     *
     * @param userId the user ID to add
     * @throws DomainValidationException if the user ID is null
     */
    public void addUserId(String userId) {
        if (userId == null)
            throw new DomainValidationException("UserId cannot be null");
        if (this.ownerUserId == null) {
            this.setOwnerUserId(userId);
        }
        this.userIds.add(userId);
    }

    /**
     * Removes a user ID from this wallet.
     *
     * @param userId the user ID to remove
     * @throws DomainValidationException if the user ID is null or not associated
     *                                   with this wallet
     */
    public void removeUserId(String userId) {
        if (userId == null)
            throw new DomainValidationException("UserId cannot be null");

        if (!this.userIds.remove(userId))
            throw new DomainValidationException("UserId is not associated with this wallet");
    }

    /**
     * Replaces the transaction IDs associated with this wallet.
     *
     * @param transactionIds the new list of transaction IDs
     * @throws DomainValidationException if the list is null or contains null values
     */
    public void setTransactionIds(List<String> transactionIds) {
        if (transactionIds == null)
            throw new DomainValidationException("TransactionIds list cannot be null");

        if (transactionIds.stream().anyMatch(Objects::isNull))
            throw new DomainValidationException("TransactionIds list cannot contain null values");

        this.transactionIds.clear();
        this.transactionIds.addAll(transactionIds);
    }

    /**
     * Adds a transaction ID to this wallet.
     *
     * @param transactionId the transaction ID to add
     * @throws DomainValidationException if the transaction ID is null
     */
    public void addTransactionId(String transactionId) {
        if (transactionId == null)
            throw new DomainValidationException("TransactionId cannot be null");

        this.transactionIds.add(transactionId);
    }

    /**
     * Removes a transaction ID from this wallet.
     *
     * @param transactionId the transaction ID to remove
     * @throws DomainValidationException if the transaction ID is null or not
     *                                   associated with this wallet
     */
    public void removeTransactionId(String transactionId) {
        if (transactionId == null)
            throw new DomainValidationException("TransactionId cannot be null");

        if (!this.transactionIds.remove(transactionId))
            throw new DomainValidationException("TransactionId is not associated with this wallet");
    }

    /**
     * Updates the balance of this wallet.
     *
     * @param balance the new balance (must not be null)
     * @throws DomainValidationException if the balance is invalid
     */
    public void setBalance(BigDecimal balance) {
        if (balance == null)
            throw new DomainValidationException("Balance cannot be null");

        this.balance = balance;
    }

    public String getOwnerUserId() {
        return ownerUserId;
    }

    public void setOwnerUserId(String ownerUserId) {
        this.ownerUserId = ownerUserId;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        final var wallet = (Wallet) o;
        return id.equals(wallet.id);
    }

}