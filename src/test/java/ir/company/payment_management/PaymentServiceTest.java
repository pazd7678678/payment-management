package ir.company.payment_management;

import ir.company.payment_management.dto.PaymentRequest;
import ir.company.payment_management.dto.PaymentResponse;
import ir.company.payment_management.entity.Payment;
import ir.company.payment_management.enums.PaymentState;
import ir.company.payment_management.exeption.DuplicatePaymentException;
import ir.company.payment_management.exeption.InvalidPaymentStateException;
import ir.company.payment_management.exeption.PaymentNotFoundException;
import ir.company.payment_management.repository.PaymentRepository;
import ir.company.payment_management.service.PaymentService;
import ir.company.payment_management.service.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;
import java.util.Optional;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {
    /* not connect postgres */
    @Mock
    private PaymentRepository repository;

    @InjectMocks
    private PaymentServiceImpl paymentService;
    private PaymentRequest request;

    @BeforeEach
    void setUp() {
        request = new PaymentRequest(
                "REQ-1001",
                new BigDecimal("500000"),
                "IRR"
        );
    }

    @Test
    void shouldCreatePaymentSuccessfully() {
        when(repository.existsByRequestId("REQ-1001"))
                .thenReturn(false);
        when(repository.save(any(Payment.class)))
                .thenAnswer(invocation -> {
                    Payment payment = invocation.getArgument(0);
                    payment.setId(1L);
                    return payment;
                });
        PaymentResponse response = paymentService.createPayment(request);

        assertNotNull(response);
        assertEquals("REQ-1001", response.requestId());
        assertEquals(
                PaymentState.PENDING,
                response.state()
        );
        verify(repository).save(any(Payment.class));
    }


    @Test
    void shouldThrowExceptionWhenRequestIdAlreadyExist() {

        when(repository.existsByRequestId("REQ-1001"))
                .thenReturn(true);
        assertThrows(
                DuplicatePaymentException.class,
                () -> paymentService.createPayment(request)
        );
        verify(repository, never()).save(any(Payment.class));

    }
    @Test
    void shouldThrowExceptionWhenPaymentNotFound(){
        Long paymentId = 5L;

        when(repository.findById(paymentId))
                .thenReturn(Optional.empty());

        assertThrows(
                PaymentNotFoundException.class ,
                ()->paymentService.updatePaymentState(
                        paymentId,
                        PaymentState.SUCCESS
                )
        );
        verify(repository).findById(paymentId);
    }
    @Test
    void shouldThrowExceptionWhenPaymentStateIsNotPending(){
        Long paymentId = 4L;
        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setRequestId("REQ_1001");
        payment.setAmount(new BigDecimal("900000"));
        payment.setCurrency("IRR");
        payment.setState(PaymentState.SUCCESS);


        when(repository.findById(paymentId))
                .thenReturn(Optional.of(payment));

        assertThrows(
                InvalidPaymentStateException.class ,
                ()->paymentService.updatePaymentState(
                        paymentId,
                        PaymentState.CANCELLED
                )
        );
        verify(repository).findById(paymentId);
        verify(repository , never()).save(any(Payment.class));
    }
}
