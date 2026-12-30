package ir.company.payment_management.dto;

import ir.company.payment_management.enums.PaymentState;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        String requestId,
        BigDecimal amount,
        String currency,
        PaymentState state,
        LocalDateTime createdAt

) {
}
