package ir.company.payment_management.service;

import ir.company.payment_management.dto.PaymentRequest;
import ir.company.payment_management.dto.PaymentResponse;
import ir.company.payment_management.entity.Payment;
import ir.company.payment_management.enums.PaymentState;
import ir.company.payment_management.exeption.DuplicatePaymentException;
import ir.company.payment_management.exeption.InvalidPaymentStateException;
import ir.company.payment_management.exeption.OptimisticLockingException;
import ir.company.payment_management.exeption.PaymentNotFoundException;
import ir.company.payment_management.repository.PaymentRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository repository;

    public PaymentServiceImpl(PaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        if (repository.existsByRequestId(request.requestId())) {
            throw new DuplicatePaymentException("Payment Request Already Exist");
        }
        Payment payment = new Payment();
        payment.setRequestId(request.requestId());
        payment.setAmount(request.amount());
        payment.setCurrency(request.currency());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setState(PaymentState.PENDING);
        Payment save = repository.save(payment);
        return mapToResponse(save);
    }


    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByRequestId(String requestId) {
        Payment payment = repository.findByRequestId(requestId);
        if (payment == null){
            throw new PaymentNotFoundException("Payment Not found");
        }


        return mapToResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse updatePaymentState(Long id, PaymentState newState) {
        Optional<Payment> paymentOptional = repository.findById(id);
        if (paymentOptional == null || paymentOptional.isEmpty())
            throw  new PaymentNotFoundException("Payment Not Found");
        Payment payment = paymentOptional.get();

        if (payment.getState() != PaymentState.PENDING)
            throw new InvalidPaymentStateException("Payment state cannot be changed");

        payment.setState(newState);
        try {
            repository.flush();
        }catch (ObjectOptimisticLockingFailureException e){
            throw  new OptimisticLockingException(
                    "Payment was modified by another transaction"
            );
        }

        return mapToResponse(payment);
    }


    private PaymentResponse mapToResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getRequestId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getState(),
                payment.getCreatedAt()
        );
    }
}
