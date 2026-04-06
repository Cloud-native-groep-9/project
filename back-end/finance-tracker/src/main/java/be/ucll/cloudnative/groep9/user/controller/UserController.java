package be.ucll.cloudnative.groep9.user.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.user.dto.AuthenticationRequest;
import be.ucll.cloudnative.groep9.user.dto.AuthenticationResponse;
import be.ucll.cloudnative.groep9.user.dto.UserInput;
import be.ucll.cloudnative.groep9.user.dto.UserResponse;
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

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public AuthenticationResponse login(@RequestBody AuthenticationRequest authenticationRequest) {
        return userService.authenticate(authenticationRequest.email(), authenticationRequest.password());
    }

    @PostMapping("/signup")
    public User signup(@Valid @RequestBody UserInput userDto) {
        return userService.signup(userDto);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable UUID id) {
        return userService.getUserById(new UserId(id));
    }

    @GetMapping("/search/name")
    public List<User> getUserByName(@RequestParam String name) {
        return userService.getUserByName(name);
    }

    @GetMapping("/search/email")
    public User getUserByEmail(@RequestParam String email) {
        return userService.getUserByEmail(email);
    }

    @PutMapping("/{id}")
    public User updateUser(@Valid @RequestBody UserInput userInput) {
        return userService.updateUser(userInput);
    }

    @DeleteMapping("/{id}")
    public UserResponse deleteUser(@PathVariable UUID id) {
        return userService.delete(new UserId(id));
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