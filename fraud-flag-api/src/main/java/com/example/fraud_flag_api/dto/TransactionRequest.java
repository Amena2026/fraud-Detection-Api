package com.example.fraud_flag_api.dto;

import lombok.Data;
import java.time.LocalDateTime;


// api caller will send these fields: the cardID, amount, merchantCategory & timestamp in
// the request body
@Data
public class TransactionRequest {
    private String cardId;
    private Double amount;
    private String merchantCategory;
    private LocalDateTime timestamp;
}
