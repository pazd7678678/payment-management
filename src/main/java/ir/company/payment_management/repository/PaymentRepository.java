package ir.company.payment_management.repository;

import ir.company.payment_management.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository  extends JpaRepository<Payment , Long> {

    Optional<Payment> paymentFindByRequestId(String requestId);
    Boolean existsByRequestId(String requestId);
}
