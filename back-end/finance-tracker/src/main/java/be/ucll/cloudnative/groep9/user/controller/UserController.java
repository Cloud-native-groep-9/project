package be.ucll.cloudnative.groep9.user.controller;

import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.user.dto.AuthenticationRequest;
import be.ucll.cloudnative.groep9.user.dto.AuthenticationResponse;
import be.ucll.cloudnative.groep9.user.dto.UserDTO;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.user.service.UserService;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public User createUser(@RequestBody @Valid UserDTO userDTO) {
        User user = new User(
                userDTO.name(),
                userDTO.email(),
                userDTO.password());
        return userService.createUser(user);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable UUID id) {
        return userService.getUserById(new UserId(id))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search/name")
    public List<User> getUserByName(@RequestParam String name) {
        return userService.getUserByName(name);
    }

    @GetMapping("/search/email")
    public ResponseEntity<User> getUserByEmail(@RequestParam String email) {
        return userService.getUserByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable UUID id, @RequestBody @Valid UserDTO userDTO) {
        User user = new User(
                userDTO.name(),
                userDTO.email(),
                userDTO.password());
        return userService.updateUser(new UserId(id), user)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(new UserId(id));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public AuthenticationResponse login(@RequestBody AuthenticationRequest authenticationRequest) {
        return userService.authenticate(authenticationRequest.email(), authenticationRequest.password());
    }

    @PostMapping("/signup")
    public AuthenticationResponse signup(@Valid @RequestBody UserDTO userDto) {
        userService.signup(userDto);
        return userService.authenticate(userDto.email(), userDto.password());
    }

    @GetMapping("/me/wallets")
    public ResponseEntity<List<Wallet>> getMyWallets(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getSubject();
        List<Wallet> wallets = userService.getWalletsByUserEmail(email);
        return ResponseEntity.ok(wallets);
    }

    @GetMapping("/me/transactions")
    public ResponseEntity<List<Transaction>> getMyTransactions(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getSubject();
        List<Transaction> transactions = userService.getTransactionsByUserEmail(email);
        return ResponseEntity.ok(transactions);
    }

}