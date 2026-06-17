package com.example.fraud_flag_api.controller;

import com.example.fraud_flag_api.dto.TransactionRequest;
import com.example.fraud_flag_api.model.Transaction;
import com.example.fraud_flag_api.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // method for handling post requests to the /transactions endpoint
    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@RequestBody TransactionRequest request) {
        Transaction saved = transactionService.processTransaction(request);
        return ResponseEntity.ok(saved);
    }

    // handles get requests to list all transactions
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    // handles get requests to list a transaction specified by the given ID
    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }
}