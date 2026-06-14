package com.example.fraud_flag_api.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity // tells JPA this file maps to a database table
@Data   // generates all of the getters, setters and constructors automatically for us
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cardId;
    private Double amount;
    private String merchantCategory;
    private LocalDateTime timestamp;
    private boolean flagged;
    private String flagReason;
}
