package com.example.fraud_flag_api.service;

import com.example.fraud_flag_api.dto.TransactionRequest;
import com.example.fraud_flag_api.model.Transaction;
import com.example.fraud_flag_api.repository.TransactionRepository;
import com.example.fraud_flag_api.exception.TransactionNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void shouldFlagHighAmountTransaction() {
        TransactionRequest request = new TransactionRequest();
        request.setCardId("card-001");
        request.setAmount(1500.0);
        request.setMerchantCategory("retail");
        request.setTimestamp(LocalDateTime.now());


        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.processTransaction(request);

        assertTrue(result.isFlagged());
        assertEquals("High transaction amount", result.getFlagReason());
    }

    @Test
    void shouldNotFlagNormalTransaction() {
        TransactionRequest request = new TransactionRequest();
        request.setCardId("card-002");
        request.setAmount(50.0);
        request.setMerchantCategory("grocery");
        request.setTimestamp(LocalDateTime.now());

        when(transactionRepository.findByCardIdAndTimestampAfter(any(), any()))
                .thenReturn(Collections.emptyList());
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.processTransaction(request);

        assertFalse(result.isFlagged());
        assertNull(result.getFlagReason());
    }

    @Test
    void shouldFlagSuspiciousMerchant() {
        TransactionRequest request = new TransactionRequest();
        request.setCardId("card-003");
        request.setAmount(20.0);
        request.setMerchantCategory("gambling");
        request.setTimestamp(LocalDateTime.now());

        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.processTransaction(request);

        assertTrue(result.isFlagged());
        assertEquals("Suspicious merchant category", result.getFlagReason());
    }

    @Test
    void shouldFlagHighVelocityTransactions() {
        TransactionRequest request = new TransactionRequest();
        request.setCardId("card-004");
        request.setAmount(20.0);
        request.setMerchantCategory("grocery");
        request.setTimestamp(LocalDateTime.now());

        List<Transaction> recentTransactions = List.of(new Transaction(), new Transaction(), new Transaction());

        when(transactionRepository.findByCardIdAndTimestampAfter(any(), any()))
                .thenReturn(recentTransactions);
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.processTransaction(request);

        assertTrue(result.isFlagged());
        assertEquals("Too many transactions in a short window", result.getFlagReason());
    }

    @Test
    void shouldThrowWhenTransactionNotFound() {
        when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class,
                () -> transactionService.getTransactionById(99L));
    }
}