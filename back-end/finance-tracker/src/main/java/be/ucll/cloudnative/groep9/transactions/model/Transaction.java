package be.ucll.cloudnative.groep9.transactions.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Document(collection = "transactions")
public class Transaction {

    @Id
    private final TransactionId id;
    private final LocalDateTime transactionDate;

    @NotNull(message = "Amount is required")
    @PositiveOrZero(message = "Amount cannot be negative")
    private Float amount;

    private String description;

    @NotNull(message = "Category is required")
    private Category category;

    @DocumentReference
    private List<Wallet> wallets;

    /**
     * Factory constructor voor het registreren van een nieuwe transactie.
     * <p>
     * Gebruik deze constructor bij het uitvoeren van een trade. Het genereert
     * automatisch een unieke {@link TransactionId} en zet de huidige timestamp.
     * De gekoppelde wallets bepalen uit welke budgetten (bijv. League Stash)
     * de middelen afkomstig zijn.
     *
     * @param amount      De waarde van de transactie (mag niet negatief zijn).
     * @param description Details over de trade (bijv. "Bought 100 Divines at dip").
     * @param category    De strategie (bijv. MARKET_DIP, BULK_PREMIUM).
     * @param wallets     De lijst met wallets die betrokken zijn bij deze
     *                    transactie.
     */
    public Transaction(Float amount, String description, Category category, List<Wallet> wallets) {
        this.id = new TransactionId();
        this.transactionDate = LocalDateTime.now();
        this.amount = amount;
        this.description = description;
        this.category = category;
        this.wallets = (wallets != null) ? wallets : new ArrayList<>();
    }

    /**
     * Interne constructor voor Spring Data MongoDB hydratatie.
     * <p>
     * Deze constructor wordt door het framework gebruikt om bestaande trades
     * vanuit de database te reconstrueren naar Java objecten, inclusief de
     * referenties naar de bijbehorende wallets via {@link DocumentReference}.
     */
    @PersistenceCreator
    protected Transaction(TransactionId id, LocalDateTime transactionDate,
            Float amount, String description, Category category, List<Wallet> wallets) {
        this.id = id;
        this.transactionDate = transactionDate;
        this.amount = amount;
        this.description = description;
        this.category = category;
        this.wallets = (wallets != null) ? wallets : new ArrayList<>();
    }

    public TransactionId getId() {
        return id;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public Float getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public List<Wallet> getWallets() {
        return wallets;
    }

    public void setAmount(Float amount) {
        if (amount < 0)
            throw new IllegalArgumentException("Amount cannot be negative");
        this.amount = amount;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setWallets(List<Wallet> wallets) {
        this.wallets = (wallets != null) ? wallets : new ArrayList<>();
    }

    /**
     * Voegt een wallet toe aan het profiel van de gebruiker.
     * 
     * @param wallet De toe te voegen wallet.
     */
    public void addWallet(Wallet wallet) {
        if (this.wallets == null)
            this.wallets = new ArrayList<>();
        this.wallets.add(wallet);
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
