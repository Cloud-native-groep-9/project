package be.ucll.cloudnative.groep9.user.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

@Document(collection = "users")
public class User {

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
    private List<Wallet> wallets;

    /**
     * Factory constructor voor het registreren van een nieuwe gebruiker.
     * <p>
     * Gebruik deze constructor bij de initiële creatie van een account. Het
     * genereert
     * een unieke {@link UserId} die als permanente referentie dient voor alle
     * gekoppelde wallets en trades binnen het systeem.
     *
     * @param name     De volledige naam of weergavenaam van de gebruiker.
     * @param email    Het unieke e-mailadres (dient als login-identifier).
     * @param password Het gehashte wachtwoord voor authenticatie.
     */
    public User(String name, String email, String password) {
        this.id = new UserId();
        this.name = name;
        this.email = email;
        this.password = password;
        this.wallets = new ArrayList<>();
    }

    /**
     * Interne constructor voor Spring Data MongoDB hydratatie.
     * <p>
     * Deze constructor stelt het framework in staat om bestaande
     * gebruikersprofielen
     * op te bouwen vanuit de database. De {@link DocumentReference} zorgt ervoor
     * dat
     * de gekoppelde wallets geladen worden via hun identifiers.
     * * @param id De unieke identifier uit de database.
     * 
     * @param name     De naam van de gebruiker.
     * @param email    Het e-mailadres.
     * @param password Het wachtwoord.
     * @param wallets  De lijst met gerefereerde wallets.
     */
    @PersistenceCreator
    protected User(UserId id, String name, String email, String password, List<Wallet> wallets) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.wallets = (wallets != null) ? wallets : new ArrayList<>();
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

    public List<Wallet> getWallets() {
        return wallets;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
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

        final var user = (User) o;
        return id.equals(user.id);
    }
}