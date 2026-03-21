package be.ucll.cloudnative.groep9.wallet.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import be.ucll.cloudnative.groep9.user.model.User;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Document(collection = "wallets")
public class Wallet {

    @Id
    private final WalletId id;

    @NotNull(message = "name cannot be null.")
    private String name;

    @PositiveOrZero(message = "Budget cannot be less than 0.")
    private Float budget;

    @DocumentReference(lazy = true)
    private List<User> users;

    /**
     * Factory constructor voor het creëren van een nieuwe wallet.
     * <p>
     * Wordt gebruikt om een nieuwe financiële container aan te maken voor een
     * specifieke PoE league of trading strategie. Het budget start standaard op 0.
     *
     * @param name De unieke naam van de wallet (bijv. "Currency Flip Stash").
     */
    public Wallet(String name) {
        this.id = new WalletId();
        this.name = name;
        this.budget = 0.0f;
        this.users = new ArrayList<>();
    }

    /**
     * Interne constructor voor Spring Data MongoDB hydratatie.
     * <p>
     * Reconstrueert de wallet vanuit de database. De {@link PersistenceCreator}
     * zorgt ervoor dat de bestaande {@link WalletId} en de lijst met gekoppelde
     * gebruikers correct worden ingeladen.
     * * @param id De unieke identifier uit de database.
     * 
     * @param name   De naam van de wallet.
     * @param budget Het huidige saldo.
     * @param users  De lijst met gebruikers die toegang hebben tot deze wallet.
     */
    @PersistenceCreator
    protected Wallet(WalletId id, String name, Float budget, List<User> users) {
        this.id = id;
        this.name = name;
        this.budget = budget;
        this.users = (users != null) ? users : new ArrayList<>();
    }

    public WalletId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Float getBudget() {
        return budget;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBudget(Float budget) {
        if (budget < 0)
            throw new IllegalArgumentException("Budget cannot be less than 0.");
        this.budget = budget;
    }

    public void setUsers(List<User> users) {
        this.users = (users != null) ? users : new ArrayList<>();
    }

    /**
     * Voegt een gebruiker toe aan de lijst van gemachtigden voor deze wallet.
     * 
     * @param user De toe te voegen gebruiker.
     */
    public void addUser(User user) {
        if (this.users == null) {
            this.users = new ArrayList<>();
        }
        this.users.add(user);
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
