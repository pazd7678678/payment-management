package ir.company.payment_management.controller;

import ir.company.payment_management.dto.PaymentRequest;
import ir.company.payment_management.dto.PaymentResponse;
import ir.company.payment_management.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/paymenys")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping()
    public PaymentResponse createPayment(@Valid @RequestBody
                                                 PaymentRequest request) {

        return paymentService.createPayment(request);

    }
    @GetMapping("/{id}")
    public  PaymentResponse getPayment(String requestId){
        return paymentService.getPaymentByRequestId(requestId);
    }
}
