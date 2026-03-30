package be.ucll.cloudnative.groep9.user.service;

import be.ucll.cloudnative.groep9.user.dto.AuthenticationResponse;
import be.ucll.cloudnative.groep9.user.dto.UserDTO;
import be.ucll.cloudnative.groep9.user.model.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Autowired
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;

    }

    public User createUser(User user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    public Optional<User> getUserById(UserId id){
        return userRepository.findById(id);
    }

    public List<User> getUserByName(String name){
        return userRepository.findByName(name);
    }

    public Optional<User> getUserByEmail(String email){
        return userRepository.findByEmail(email);
    }

    public Optional<User> updateUser(UserId id, User user){
        return userRepository.findById(id).map(existingUser -> {
            existingUser.setName(user.getName());
            existingUser.setEmail(user.getEmail());
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
            return userRepository.save(existingUser);
        });
    }

    public void deleteUser(UserId id){
        userRepository.deleteById(id);
    }

    public AuthenticationResponse authenticate(String email, String password){
        final var usernamePasswordAuthentication = new UsernamePasswordAuthenticationToken(email, password);
        final var authentication = authenticationManager.authenticate(usernamePasswordAuthentication);
        final var user = ((UserDetailsImpl) authentication.getPrincipal()).getUser();
        final var token = jwtService.generateToken(user);

        return new AuthenticationResponse(
                "Authentication successful!",
                token,
                user.getId().toString(),
                user.getEmail(),
                user.getName(),
                user.getRole().name()
        );
    }
    public User signup(UserDTO userDto){
        if (userRepository.existsByEmail(userDto.email()))
            throw new IllegalArgumentException("Email already in use");
        User user = new User(
                userDto.name(),
                userDto.email(),
                passwordEncoder.encode(userDto.password()),
                Role.USER
        );
        return userRepository.save(user);
    }

}
