package ir.company.payment_management;

import ir.company.payment_management.dto.PaymentRequest;
import ir.company.payment_management.dto.PaymentResponse;
import ir.company.payment_management.enums.PaymentState;
import ir.company.payment_management.repository.PaymentRepository;
import ir.company.payment_management.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
public class PaymentControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PaymentService paymentService;

    /* connect to postgres */
    @Test
    void shouldCreatePaymentThroughRestApi() throws Exception {
        String json = """
                         {
                         "requestId":"API-TEST_1001-parisa",
                         "amount":"75574",
                         "currency":"IRR"
                }
                """;

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId")
                        .value("API-TEST_1001-parisa"))
                .andExpect(jsonPath("$.state")
                        .value("PENDING"));

    }

    @Test
    void shouldGetPaymentThoughRestApi() throws Exception {
        PaymentRequest request = new PaymentRequest(
                "API-TEST_1002",
                new BigDecimal("565"),
                "IRR"
        );
        paymentService.createPayment(request);

        mockMvc.perform(get("/api/payments/API-TEST_1002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId")
                        .value("API-TEST_1002"))
                .andExpect(jsonPath("$.amount")
                        .value(565))
                .andExpect(jsonPath("$.state")
                        .value("PENDING"));

    }

    @Test
    void shouldUpdatePaymentStateThroughRestApi() throws Exception {
        PaymentRequest request = new PaymentRequest(
                "API-TEST-1003",
                new BigDecimal("7675"),
                "IRR"
        );
        PaymentResponse response = paymentService.createPayment(request);
        mockMvc.perform(put(
                        "/api/payments/" + response.id() + "/status/SUCCESS"
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId")
                        .value("API-TEST-1003"))
                .andExpect(jsonPath("$.state")
                        .value("SUCCESS"));


    }

    @Test
    void shouldReturn404WhenPaymentNotFound() throws Exception {
        mockMvc.perform(get("/api/payments/NOT-EXIST-1001"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenPaymentStateIsInvalid() throws Exception {
        PaymentRequest  request = new PaymentRequest(
                "API-TEST-1004",
                new BigDecimal("76734"),
                "IRR"
        );

        PaymentResponse response = paymentService.createPayment(request);
        paymentService.updatePaymentState(
                response.id(),
                PaymentState.SUCCESS
        );

        mockMvc.perform(
                put("/api/payments/"+response.id()+"/status/CANCELLED")
        ).andExpect(status().isBadRequest());
    }
}
