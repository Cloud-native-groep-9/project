package be.ucll.cloudnative.groep9.user.service;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import be.ucll.cloudnative.groep9.user.model.User;

public record UserDetailsImpl(User user) implements UserDetails {
    public User getUser() {
        return user;
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // We gaan authorities momenteel niet implementeren
        return null;
    }
}
