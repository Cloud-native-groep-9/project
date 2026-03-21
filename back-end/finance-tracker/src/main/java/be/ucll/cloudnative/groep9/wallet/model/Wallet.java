package be.ucll.cloudnative.groep9.wallet.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;

@Entity(name = "wallet")
public class Wallet {

    @EmbeddedId
    private WalletId id;

    @NotNull(message = "name cannot be null.")
    private String name;

    private Float budget;

    public Wallet(String name) {
        this.id = new WalletId();
        setBudget((float) 0);
        setName(name);
    }

    protected Wallet() {
    }

    public WalletId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Float getBudget() {
        return budget;
    }

    public void setBudget(Float budget) {
        if (budget < 0) {
            throw new IllegalArgumentException("Budget cannot be less than 0.");
        }
        this.budget = budget;
    }

}
