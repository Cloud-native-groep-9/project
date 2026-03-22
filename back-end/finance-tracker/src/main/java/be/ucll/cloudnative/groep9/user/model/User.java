package be.ucll.cloudnative.groep9.user.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import be.ucll.cloudnative.groep9.validation.DomainValidationException;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

@Document(collection = "users")
public final class User {

    @Id
    private final UserId id;

    @NotNull(message = "Name cannot be null.")
    private String name;

    @Indexed(unique = true)
    @Email(message = "Email format is invalid, example email format: user@example.com")
    private String email;

    @NotNull(message = "Password cannot be null.")
    private String password;

    @DocumentReference(lazy = true)
    private final List<Wallet> wallets = new ArrayList<>();

    /**
     * Creates a new user.
     *
     * This constructor is used when creating a new user in the application.
     * It generates a new {@link UserId} and initializes the user with the
     * provided data.
     *
     * @param name     the name of the user (must not be null or empty)
     * @param email    the email of the user (must not be null or empty)
     * @param password the password of the user (must not be null or empty)
     * @throws DomainValidationException if any validation rule is violated
     */
    public User(String name, String email, String password) {
        this.id = new UserId();

        setName(name);
        setEmail(email);
        setPassword(password);
    }

    /**
     * Creates a new user with an initial list of wallets.
     *
     * This constructor is used when creating a user together with their wallets.
     *
     * @param name     the name of the user (must not be null or empty)
     * @param email    the email of the user (must not be null or empty)
     * @param password the password of the user (must not be null or empty)
     * @param wallets  the wallets to associate with this user
     * @throws DomainValidationException if any validation rule is violated
     */
    public User(String name, String email, String password, List<Wallet> wallets) {
        this.id = new UserId();

        setName(name);
        setEmail(email);
        setPassword(password);
        setWallets(wallets);
    }

    /**
     * Constructor used by the persistence layer.
     *
     * This constructor is intended exclusively for MongoDB to rehydrate a
     * {@link User} from the database. It should not be used directly in
     * application code.
     *
     * @param id       the user identifier
     * @param name     the name of the user
     * @param email    the email of the user
     * @param password the password of the user
     * @param wallets  the wallets associated with the user
     */
    @PersistenceCreator
    protected User(UserId id, String name, String email, String password, List<Wallet> wallets) {
        this.id = id;

        setName(name);
        setEmail(email);
        setPassword(password);
        setWallets(wallets);
    }

    /**
     * @return the unique identifier of this user
     */
    public UserId getId() {
        return id;
    }

    /**
     * @return the name of this user
     */
    public String getName() {
        return name;
    }

    /**
     * @return the email of this user
     */
    public String getEmail() {
        return email;
    }

    /**
     * @return the password of this user
     */
    public String getPassword() {
        return password;
    }

    /**
     * Returns an unmodifiable view of the wallets associated with this user.
     *
     * @return the wallets of this user
     */
    public List<Wallet> getWallets() {
        return Collections.unmodifiableList(wallets);
    }

    /**
     * Updates the name of this user.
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
     * Updates the email of this user.
     *
     * @param email the new email (must not be null or empty)
     * @throws DomainValidationException if the email is invalid
     */
    public void setEmail(String email) {
        if (email == null || email.isBlank())
            throw new DomainValidationException("Email cannot be null or empty");

        this.email = email;
    }

    /**
     * Updates the password of this user.
     *
     * @param password the new password (must not be null or empty)
     * @throws DomainValidationException if the password is invalid
     */
    public void setPassword(String password) {
        if (password == null || password.isBlank())
            throw new DomainValidationException("Password cannot be null or empty");

        this.password = password;
    }

    /**
     * Replaces the current list of wallets with the provided list.
     *
     * @param wallets the new list of wallets
     * @throws DomainValidationException if the list is null or contains null values
     */
    public void setWallets(List<Wallet> wallets) {
        if (wallets == null)
            throw new DomainValidationException("Wallets list cannot be null");
        if (wallets.stream().anyMatch(Objects::isNull))
            throw new DomainValidationException("Wallets list cannot contain null values");

        this.wallets.clear();
        this.wallets.addAll(wallets);
    }

    /**
     * Adds a wallet to this user.
     *
     * @param wallet the wallet to add
     * @throws DomainValidationException if the wallet is null
     */
    public void addWallet(Wallet wallet) {
        if (wallet == null)
            throw new DomainValidationException("Wallet cannot be null");

        this.wallets.add(wallet);
    }

    /**
     * Removes a wallet from this user.
     *
     * @param wallet the wallet to remove
     * @throws DomainValidationException if the wallet is null or not associated
     *                                   with this user
     */
    public void removeWallet(Wallet wallet) {
        if (wallet == null)
            throw new DomainValidationException("Wallet cannot be null");
        if (!wallets.remove(wallet))
            throw new DomainValidationException("Wallet is not associated with this user");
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

        final var user = (User) o;
        return id.equals(user.id);
    }
}