package ir.company.payment_management.service;

import ir.company.payment_management.dto.PaymentRequest;
import ir.company.payment_management.dto.PaymentResponse;
import ir.company.payment_management.entity.Payment;
import ir.company.payment_management.enums.PaymentState;
import ir.company.payment_management.repository.PaymentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository repository;

    public PaymentServiceImpl(PaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        if (repository.existsByRequestId(request.requestId())) {
            throw new IllegalArgumentException("Duplicated RequestId");
        }
        Payment payment = new Payment();
        payment.setRequestId(request.requestId());
        payment.setAmount(request.amount());
        payment.setCurrency(request.currency());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setState(PaymentState.PENDING);
        Optional<Payment> save = repository.save(payment);
        return mapToResponse(save);
    }


    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByRequestId(String requestId) {
        Optional<Payment> payment = repository.findByRequestId(requestId);
        if (payment.isEmpty()) {
            throw new IllegalArgumentException("Payment Not found");

        }
        return mapToResponse(payment);
    }



    private PaymentResponse mapToResponse(Optional<Payment> payment) {
        return new PaymentResponse(
                payment.get().getId(),
                payment.get().getRequestId(),
                payment.get().getAmount(),
                payment.get().getCurrency(),
                payment.get().getState(),
                payment.get().getCreatedAt()
        );
    }
}
