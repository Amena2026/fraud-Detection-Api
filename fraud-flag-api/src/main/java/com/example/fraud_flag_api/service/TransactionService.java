package com.example.fraud_flag_api.service;

import com.example.fraud_flag_api.dto.TransactionRequest;
import com.example.fraud_flag_api.model.Transaction;
import com.example.fraud_flag_api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public Transaction processTransaction(TransactionRequest request) {
        Transaction transaction = new Transaction();
        transaction.setCardId(request.getCardId());
        transaction.setAmount(request.getAmount());
        transaction.setMerchantCategory(request.getMerchantCategory());
        transaction.setTimestamp(request.getTimestamp());
        transaction.setFlagged(false);
        transaction.setFlagReason(null);

        return transactionRepository.save(transaction);
    }
}