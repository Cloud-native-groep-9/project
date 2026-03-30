package be.ucll.cloudnative.groep9.user.service;

import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetailsImpl loadUserByUsername(String email) {
        return new UserDetailsImpl(userRepository.findByEmail(email).orElseThrow());
    }
}
