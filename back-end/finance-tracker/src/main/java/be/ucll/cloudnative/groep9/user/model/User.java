package be.ucll.cloudnative.groep9.user.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

@Entity(name = "user")
public class User {

    @EmbeddedId
    private UserId id;

    @NotNull(message = "name cannot be null.")
    private String name;

    @Email(message = "Email format is invalid, example email format: user@example.com")
    private String email;

    @NotNull(message = "Password cannot be null.")
    private String password;

    public User(String name, String email, String password) {
        this.id = new UserId();
        this.name = name;
        this.password = password;
        this.email = email;
    }

    protected User() {
    }

    public UserId getId() {
        return id;
    }

    public String getname() {
        return name;
    }

    public void setname(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean equals(User user) {
        return this.id.equals(user.getId()) && this.name.equals(user.getname())
                && this.email.equals(user.getEmail()) && this.password.equals(user.getPassword());
    }
}
