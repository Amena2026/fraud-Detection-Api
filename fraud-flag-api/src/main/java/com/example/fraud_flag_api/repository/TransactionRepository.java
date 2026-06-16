package com.example.fraud_flag_api.repository;

import com.example.fraud_flag_api.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByCardIdAndTimestampAfter(String cardId, LocalDateTime timestamp);
}