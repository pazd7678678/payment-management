package ir.company.payment_management;

import ir.company.payment_management.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
public class PaymentControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PaymentRepository paymentRepository;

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
}
