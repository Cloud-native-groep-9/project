package be.ucll.cloudnative.groep9.user.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import be.ucll.cloudnative.groep9.validation.DomainValidationException;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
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

    @NotNull(message = "Role cannot be null.")
    private Role role;

    private final List<WalletId> walletIds = new ArrayList<>();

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
     * @param role     the role of the user (must not be null)
     *
     * @throws DomainValidationException if any validation rule is violated
     */
    public User(String name, String email, String password, Role role) {
        this.id = new UserId();

        setName(name);
        setEmail(email);
        setPassword(password);
        setRole(role);
    }

    /**
     * Creates a new user with an initial list of wallet IDs.
     *
     * This constructor is used when creating a user together with their wallets.
     *
     * @param name      the name of the user (must not be null or empty)
     * @param email     the email of the user (must not be null or empty)
     * @param password  the password of the user (must not be null or empty)
     * @param role      the role of the user (must not be null)
     * @param walletIds the IDs of the wallets to associate with this user
     *
     * @throws DomainValidationException if any validation rule is violated
     */
    public User(String name, String email, String password, Role role, List<WalletId> walletIds) {
        this.id = new UserId();

        setName(name);
        setEmail(email);
        setPassword(password);
        setRole(role);
        setWalletIds(walletIds);
    }

    /**
     * Constructor used by the persistence layer.
     *
     * This constructor is intended exclusively for MongoDB to rehydrate a
     * {@link User} from the database. It should not be used directly in
     * application code.
     *
     * @param id        the user identifier
     * @param name      the name of the user
     * @param email     the email of the user
     * @param password  the password of the user
     * @param role      the role of the user
     * @param walletIds the IDs of the wallets associated with the user
     */
    @PersistenceCreator
    User(UserId id, String name, String email, String password, Role role, List<WalletId> walletIds) {
        this.id = id;

        setName(name);
        setEmail(email);
        setPassword(password);
        setRole(role);
        setWalletIds(walletIds);
    }

    public UserId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public List<WalletId> getWalletIds() {
        return Collections.unmodifiableList(walletIds);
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

    public void setRole(Role role) {
        if (role == null)
            throw new DomainValidationException("Role cannot be null");

        this.role = role;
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
     * Adds a wallet ID to this user.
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
     * Removes a wallet ID from this user.
     *
     * @param walletId the wallet ID to remove
     * @throws DomainValidationException if the wallet ID is {@code null} or not
     *                                   associated with this user
     */
    public void removeWalletId(WalletId walletId) {
        if (walletId == null)
            throw new DomainValidationException("WalletId cannot be null");

        if (!this.walletIds.remove(walletId))
            throw new DomainValidationException("WalletId is not associated with this user");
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