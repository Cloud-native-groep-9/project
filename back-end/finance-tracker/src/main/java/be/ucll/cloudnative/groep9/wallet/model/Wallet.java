package be.ucll.cloudnative.groep9.wallet.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.validation.DomainValidationException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Document(collection = "wallets")
public final class Wallet {

    @Id
    private final WalletId id;

    @NotNull(message = "Name cannot be null.")
    private String name;

    @NotNull(message = "Budget is required.")
    @PositiveOrZero(message = "Budget cannot be negative.")
    private BigDecimal budget;

    @DocumentReference(lazy = true)
    private final List<User> users = new ArrayList<>();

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
        this.id = new WalletId();

        setName(name);
        this.budget = BigDecimal.ZERO;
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
    Wallet(WalletId id, String name, BigDecimal budget, List<User> users) {
        this.id = id;

        setName(name);
        setBudget(budget);
        setUsers(users);
    }

    /**
     * @return the unique identifier of this wallet
     */
    public WalletId getId() {
        return id;
    }

    /**
     * @return the name of this wallet
     */
    public String getName() {
        return name;
    }

    /**
     * @return the current budget of this wallet
     */
    public BigDecimal getBudget() {
        return budget;
    }

    /**
     * Returns an unmodifiable view of the users associated with this wallet.
     *
     * @return the users of this wallet
     */
    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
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
     * Replaces the users associated with this wallet.
     *
     * @param users the new list of users
     * @throws DomainValidationException if the list is null or contains null values
     */
    public void setUsers(List<User> users) {
        if (users == null)
            throw new DomainValidationException("Users list cannot be null");
        if (users.stream().anyMatch(Objects::isNull))
            throw new DomainValidationException("Users list cannot contain null values");

        this.users.clear();
        this.users.addAll(users);
    }

    /**
     * Adds a user to this wallet.
     *
     * @param user the user to add
     * @throws DomainValidationException if the user is null
     */
    public void addUser(User user) {
        if (user == null)
            throw new DomainValidationException("User cannot be null");

        this.users.add(user);
    }

    /**
     * Removes a user from this wallet.
     *
     * @param user the user to remove
     * @throws DomainValidationException if the user is null or not associated with
     *                                   this wallet
     */
    public void removeUser(User user) {
        if (user == null)
            throw new DomainValidationException("User cannot be null");
        if (!users.remove(user))
            throw new DomainValidationException("User is not associated with this wallet");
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