package ir.company.payment_management.service;

import ir.company.payment_management.dto.PaymentRequest;
import ir.company.payment_management.dto.PaymentResponse;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentService {
    PaymentResponse createPayment(PaymentRequest request);
    PaymentResponse getPaymentByRequestId(String requestId);
}
