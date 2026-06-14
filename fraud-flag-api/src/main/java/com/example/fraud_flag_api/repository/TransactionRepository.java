package com.example.fraud_flag_api.repository;

import com.example.fraud_flag_api.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}