package be.ucll.cloudnative.groep9.transactions.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;

import be.ucll.cloudnative.groep9.validation.DomainValidationException;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Document(collection = "transactions")
public final class Transaction {

    @Id
    private final TransactionId id;
    private Instant transactionDate;

    // for testing purposes
    public void setTransactionDate(Instant date) {
        this.transactionDate = date;
    }

    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    private String description;
    @NotNull(message = "Category is required")

    private Category category;

    private final List<WalletId> walletIds = new ArrayList<>();

    /**
     * Creates a new transaction.
     *
     * This factory constructor is used when registering a new transaction.
     * It generates a unique {@link TransactionId} and sets the current timestamp.
     * The provided wallet IDs determine the wallets involved in this transaction.
     *
     * @param amount      the amount of the transaction (must be non-negative)
     * @param description the description of the transaction, or {@code null}
     * @param category    the category of the transaction
     * @param walletIds   the IDs of the wallets involved in this transaction
     *
     * @throws DomainValidationException if any validation rule is violated
     */
    public Transaction(BigDecimal amount, String description, Category category, List<WalletId> walletIds) {
        this.id = new TransactionId();
        this.transactionDate = Instant.now();

        setAmount(amount);
        setCategory(category);
        setDescription(description);
        setWalletIds(walletIds);
    }

    /**
     * Creates a transaction from persisted data.
     *
     * This constructor is used exclusively by the persistence layer (Spring Data
     * MongoDB)
     * to rehydrate a {@link Transaction} from the database.
     * It is not intended to be used directly in application code.
     *
     * @param id              the transaction identifier
     * @param transactionDate the timestamp of the transaction
     * @param amount          the amount of the transaction
     * @param description     the description of the transaction, or {@code null}
     * @param category        the category of the transaction
     * @param walletIds       the IDs of the wallets associated with this
     *                        transaction
     */
    @PersistenceCreator
    Transaction(TransactionId id, Instant transactionDate, BigDecimal amount, String description, Category category,
            List<WalletId> walletIds) {
        this.id = id;
        this.transactionDate = transactionDate;

        setAmount(amount);
        setDescription(description);
        setCategory(category);
        setWalletIds(walletIds);
    }

    public TransactionId getId() {
        return id;
    }

    public Instant getTransactionDate() {
        return transactionDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public List<WalletId> getWalletIds() {
        return Collections.unmodifiableList(walletIds);
    }

    /**
     * * Sets the amount of this transaction. * * @param amount the amount to set
     * (must be non-negative) * @throws DomainValidationException if the amount is
     * negative
     */
    public void setAmount(BigDecimal amount) {
        if (amount == null)
            throw new DomainValidationException("Amount cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) < 0)
            throw new DomainValidationException("Amount must be non-negative");
        this.amount = amount;
    }

    /**
     * * Sets the description of this transaction. * * The description is optional.
     * If provided, it must not be empty or whitespace. * * @param description the
     * description to set, or {@code null} * @throws DomainValidationException if
     * the description is empty or whitespace
     */
    public void setDescription(String description) {
        if (description != null && description.isBlank())
            throw new DomainValidationException("Description cannot be empty or whitespace");
        this.description = description;
    }

    /**
     * * Sets the category of this transaction. * * @param category the category to
     * set * @throws DomainValidationException if the category is {@code null}
     */
    public void setCategory(Category category) {
        if (category == null)
            throw new DomainValidationException("Category is required");
        this.category = category;
    }

    /**
     * Replaces the current list of wallet IDs with the provided list.
     *
     * @param walletIds the new list of wallet IDs
     * @throws DomainValidationException if the list is {@code null} or contains
     *                                   {@code null} values
     */
    public void setWalletIds(List<WalletId> walletIds) {
        if (walletIds == null)
            throw new DomainValidationException("WalletIds list cannot be null");

        if (walletIds.stream().anyMatch(Objects::isNull))
            throw new DomainValidationException("WalletIds list cannot contain null values");

        this.walletIds.clear();
        this.walletIds.addAll(walletIds);
    }

    /**
     * Adds a wallet ID to this transaction.
     *
     * @param walletId the wallet ID to add
     * @throws DomainValidationException if the wallet ID is {@code null}
     */
    public void addWalletId(WalletId walletId) {
        if (walletId == null)
            throw new DomainValidationException("WalletId cannot be null");

        this.walletIds.add(walletId);
    }

    /**
     * Removes a wallet ID from this transaction.
     *
     * @param walletId the wallet ID to remove
     * @throws DomainValidationException if the wallet ID is {@code null} or not
     *                                   associated with this transaction
     */
    public void removeWalletId(WalletId walletId) {
        if (walletId == null)
            throw new DomainValidationException("WalletId cannot be null");

        if (!this.walletIds.remove(walletId))
            throw new DomainValidationException("WalletId is not associated with this transaction");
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
        final var that = (Transaction) o;
        return id.equals(that.id);
    }
}