package com.example.fraud_flag_api.service;

import com.example.fraud_flag_api.dto.TransactionRequest;
import com.example.fraud_flag_api.model.Transaction;
import com.example.fraud_flag_api.repository.TransactionRepository;
import com.example.fraud_flag_api.exception.TransactionNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    /*
        our fraud detecion rules will be:
            1. flag any deposit greater than $1,000
            2. flag if there has been more than 3 transactions with the same card in the last 5 minutes
            3. flag if the merchant category is in a blocked list
     */
    private static final double HIGH_AMOUNT_THRESHOLD = 1000.0;
    private static final int VELOCITY_LIMIT = 3;
    private static final int VELOCITY_WINDOW_MINUTES = 5;
    private static final List<String> SUSPICIOUS_CATEGORIES = List.of("gambling", "crypto");


    public Transaction processTransaction(TransactionRequest request) {
        Transaction transaction = new Transaction();
        transaction.setCardId(request.getCardId());
        transaction.setAmount(request.getAmount());
        transaction.setMerchantCategory(request.getMerchantCategory());
        transaction.setTimestamp(request.getTimestamp());

        String flagReason = evaluateFraudRules(transaction);
        transaction.setFlagged(flagReason != null);
        transaction.setFlagReason(flagReason);


        return transactionRepository.save(transaction);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    private String evaluateFraudRules(Transaction transaction) {
        if (isHighAmount(transaction)) {
            return "High transaction amount";
        }

        if (isSuspiciousMerchant(transaction)) {
            return "Suspicious merchant category";
        }

        if (isHighVelocity(transaction)) {
            return "Too many transactions in a short window";
        }
        return null;
    }

    private boolean isHighAmount(Transaction transaction) {
        return transaction.getAmount() != null && transaction.getAmount() > HIGH_AMOUNT_THRESHOLD;
    }

    private boolean isSuspiciousMerchant(Transaction transaction) {
        return transaction.getMerchantCategory() != null
                && SUSPICIOUS_CATEGORIES.contains(transaction.getMerchantCategory().toLowerCase());
    }

    private boolean isHighVelocity(Transaction transaction) {
        LocalDateTime windowStart = transaction.getTimestamp().minusMinutes(VELOCITY_WINDOW_MINUTES);
        List<Transaction> recentTransactions = transactionRepository
                .findByCardIdAndTimestampAfter(transaction.getCardId(), windowStart);
        return recentTransactions.size() >= VELOCITY_LIMIT;
    }
}