package be.ucll.cloudnative.groep9.user.service;

import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.azure.cosmos.models.PartitionKey;

import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import be.ucll.cloudnative.groep9.user.dto.AuthenticationResponse;
import be.ucll.cloudnative.groep9.user.dto.UserInput;
import be.ucll.cloudnative.groep9.user.dto.UserResponse;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.validation.BusinessException;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;
import jakarta.validation.Valid;

@Service
@Validated
public class UserService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final WalletService walletService;
    private final TransactionService transactionService;

    public UserService(
            UserRepository userRepository,
            TransactionRepository transactionRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            @Lazy WalletService walletService, @Lazy TransactionService transactionService) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.walletService = walletService;
        this.transactionService = transactionService;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    public List<User> getUserByName(String name) {
        return userRepository.findByName(name);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found: " + email));
    }

    public User updateUser(@Valid UserInput input) {
        if (input.id() == null)
            throw new BusinessException("User ID is required for update");

        final var user = userRepository.findById(input.id())
                .orElseThrow(() -> new NotFoundException("User not found"));
        final var encodedPassword = passwordEncoder.encode(input.password());

        user.setName(input.name());
        user.setEmail(input.email());
        user.setPassword(encodedPassword);

        if (input.walletIds() != null)
            user.setWalletIds(input.walletIds());

        return userRepository.save(user);
    }

    public AuthenticationResponse authenticate(String email, String password) {
        final var usernamePasswordAuthentication = new UsernamePasswordAuthenticationToken(email, password);
        final var authentication = authenticationManager.authenticate(usernamePasswordAuthentication);
        final var user = ((UserDetailsImpl) authentication.getPrincipal()).getUser();
        final var token = jwtService.generateToken(user);

        return new AuthenticationResponse(
                "Authentication successful!",
                token,
                user.getId(),
                user.getEmail(),
                user.getName());
    }

    public User signup(UserInput userDto) {
        if (userRepository.existsByEmail(userDto.email()))
            throw new IllegalArgumentException("Email already in use");

        final var encodedPassword = passwordEncoder.encode(userDto.password());
        final var user = new User(
                userDto.name(),
                userDto.email(),
                encodedPassword);

        return userRepository.save(user);
    }

    public List<Wallet> getWalletsByUserEmail(String email) {
        final var user = getUserByEmail(email);

        return user.getWalletIds().stream()
                .map(walletService::getWalletById)
                .toList();
    }

    public List<Transaction> getTransactionsByUserEmail(String email) {
        List<Wallet> wallets = getWalletsByUserEmail(email);

        return wallets.stream()
                .flatMap(wallet -> wallet.getTransactionIds().stream())
                .distinct()
                .map(transactionId -> transactionRepository.findById(transactionId)
                        .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + transactionId)))
                .toList();
    }

    public void deleteById(String id) {
        userRepository.deleteById(id, new PartitionKey(id));
    }

    @Transactional
    public UserResponse delete(String id) {
        final var user = getUserById(id);
        final var userId = user.getId();

        final var wallets = walletService.getWalletsByUserId(userId);
        wallets.forEach(wallet -> walletService.handleWalletOnUserDelete(wallet, userId));

        deleteById(userId);

        return new UserResponse(
                "User deleted successfully",
                userId);
    }

    public List<User> getUsersByWalletId(String walletId) {
        return userRepository.findByWalletIdsContaining(walletId);
    }

    public UserResponse removeWalletFromUsers(String walletId, List<User> users) {
        final var amount = users.size();

        users.forEach(user -> user.removeWalletId(walletId));
        userRepository.saveAll(users);

        return new UserResponse(
                "Removed [" + amount + "] user(s) successfully.",
                walletId);
    }
}
