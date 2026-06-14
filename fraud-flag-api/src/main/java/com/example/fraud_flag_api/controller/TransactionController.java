package com.example.fraud_flag_api.controller;

import com.example.fraud_flag_api.dto.TransactionRequest;
import com.example.fraud_flag_api.model.Transaction;
import com.example.fraud_flag_api.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@RequestBody TransactionRequest request) {
        Transaction saved = transactionService.processTransaction(request);
        return ResponseEntity.ok(saved);
    }
}