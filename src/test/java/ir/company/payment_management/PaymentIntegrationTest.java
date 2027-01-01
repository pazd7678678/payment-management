package ir.company.payment_management;

import ir.company.payment_management.dto.PaymentRequest;
import ir.company.payment_management.dto.PaymentResponse;
import ir.company.payment_management.entity.Payment;
import ir.company.payment_management.enums.PaymentState;
import ir.company.payment_management.exeption.DuplicatePaymentException;
import ir.company.payment_management.repository.PaymentRepository;
import ir.company.payment_management.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
public class PaymentIntegrationTest {
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    void shouldCreatePaymentAndSaveItInDatabase() {
        PaymentRequest request = new PaymentRequest(
                "INTEGRATION-1001",
                new BigDecimal("85633333333333"),
                "IRR"
        );
        PaymentResponse response = paymentService.createPayment(request);
        assertNotNull(response);
        assertNotNull(response.id());

        Payment payment = paymentRepository.findByRequestId("INTEGRATION-1001");
        assertNotNull(payment);
        assertEquals("INTEGRATION-1001", payment.getRequestId());
    }

    @Test
    void shouldUpdatePaymentStateInDatabase() {
        PaymentRequest request = new PaymentRequest(
                "INTEGRATION_100000000000004",
                new BigDecimal("5555555555"),
                "IRR"
        );
        PaymentResponse created = paymentService.createPayment(request);
        PaymentResponse updated = paymentService.updatePaymentState(
                created.id(),
                PaymentState.SUCCESS
        );

        assertNotNull(updated);
        assertEquals(PaymentState.SUCCESS, updated.state());

        Payment payment = paymentRepository.findById(created.id()).orElseThrow();

        assertEquals(PaymentState.SUCCESS, payment.getState());
    }

    @Test
    void shouldNotCreateDuplicatePaymentInDatabase() {
        PaymentRequest request = new PaymentRequest(
                "DUPLICATE-1001",
                new BigDecimal("877675"),
                "IRR"
        );
        paymentService.createPayment(request);

        assertThrows(
                DuplicatePaymentException.class,
                () -> paymentService.createPayment(request)
        );
        assertEquals(1, paymentRepository.findAll()
                .stream()
                .filter(p -> p.getRequestId().equals("DUPLICATE-1001")).count());
    }
}
