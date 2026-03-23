package be.ucll.cloudnative.groep9.transactions.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import be.ucll.cloudnative.groep9.transactions.dto.TransactionInput;
import be.ucll.cloudnative.groep9.transactions.dto.TransactionResponse;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.transactions.service.TransactionService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<Transaction> getAll() {
        return transactionService.getAll();
    }

    @GetMapping("/{id}")
    public Transaction getById(@PathVariable String id) {
        return transactionService.getById(new TransactionId(UUID.fromString(id)));
    }

    @PostMapping
    public Transaction create(@Valid @RequestBody TransactionInput input) {
        return transactionService.create(input);
    }

    @PutMapping
    public Transaction update(@Valid @RequestBody TransactionInput input) {
        return transactionService.update(input);
    }

    @DeleteMapping("/{id}")
    public TransactionResponse delete(@PathVariable TransactionId id) {
        return transactionService.delete(id);
    }
}
