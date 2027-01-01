package ir.company.payment_management.controller;

import ir.company.payment_management.dto.PaymentRequest;
import ir.company.payment_management.dto.PaymentResponse;
import ir.company.payment_management.enums.PaymentState;
import ir.company.payment_management.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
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
    @GetMapping("/{requestId}")
    public  PaymentResponse getPayment(@PathVariable  String requestId){
        return paymentService.getPaymentByRequestId(requestId);
    }

    @PutMapping("/{id}/status/{state}")
    public PaymentResponse updatePayment(@PathVariable Long id , @PathVariable PaymentState state){
        return  paymentService.updatePaymentState(id , state);
    }
}
