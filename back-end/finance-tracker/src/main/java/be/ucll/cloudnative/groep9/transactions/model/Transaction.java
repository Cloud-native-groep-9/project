package be.ucll.cloudnative.groep9.transactions.model;

import java.time.LocalDateTime;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;

@Entity(name = "Transaction")
public class Transaction {

    @EmbeddedId
    private TransactionId id;

    @NotNull(message = "Transaction amount cannot be null.")
    private Float amount;

    private String description;

    @NotNull(message = "TransactionDate cannot be null.")
    private LocalDateTime transactionDate;

    @NotNull(message = "Category cannot be null.")
    private Category category;

    public Transaction(Float amount, String description, Category category) {
        this.id = new TransactionId();
        setAmount(amount);
        setDescription(description);
        setCategory(category);
        setTransactionDate(LocalDateTime.now());
    }

    protected Transaction() {
    }

    public Float getAmount() {
        return amount;
    }

    public void setAmount(Float amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
