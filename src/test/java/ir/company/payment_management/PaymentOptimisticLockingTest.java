package ir.company.payment_management;

import ir.company.payment_management.entity.Payment;
import ir.company.payment_management.enums.PaymentState;
import ir.company.payment_management.repository.PaymentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class PaymentOptimisticLockingTest {

    @Autowired
    private PaymentRepository repository;
    @Autowired
    private PlatformTransactionManager platformTransactionManager;
    @PersistenceContext
    private EntityManager entityManager;


    @Test
    void shouldAllowOnlyOneConcurrentUpdate() throws Exception {
        Long paymentId = createPayment();
        CountDownLatch bothRead = new CountDownLatch(2);
        CountDownLatch allowUpdate = new CountDownLatch(1);
        ExecutorService service = Executors.newFixedThreadPool(2);
        try {
            Callable<String> transactionA = ()->
                    updatePayment(
                            paymentId,
                            PaymentState.SUCCESS,
                            bothRead,
                            allowUpdate
                    );
            Callable<String> transactionB = ()->
                    updatePayment(
                            paymentId,
                            PaymentState.CANCELLED,
                            bothRead,
                            allowUpdate
                    );
            Future<String> resultA = service.submit(transactionA);
            Future<String> resultB = service.submit(transactionB);

            assertTrue(bothRead.await(10 , TimeUnit.SECONDS));
            allowUpdate.countDown();
            String outcomeA = resultA.get(10 , TimeUnit.SECONDS);
            String outcomeB = resultB.get(10 , TimeUnit.SECONDS);
            System.out.println("Transaction A:"+outcomeA);
            System.out.println("Transaction B:"+outcomeB);
            assertNotEquals(outcomeA , outcomeB);

            assertTrue(
                    outcomeA.equals("SUCCESS") ||
                            outcomeB.equals("SUCCESS")
            );
            assertTrue(
                    outcomeA.equals("OPTIMISTIC_LOCK_FAILED")||
                    outcomeB.equals("OPTIMISTIC_LOCK_FAILED")
            );
        }finally {
            allowUpdate.countDown();
            service.shutdownNow();
        }

    }

    private String updatePayment(
            Long id,
            PaymentState newState,
            CountDownLatch bothRead,
            CountDownLatch allowUpdate
    ) {
        TransactionTemplate transaction =
                new TransactionTemplate(platformTransactionManager);
        try {
            transaction.execute(status -> {
                Payment payment = repository.findById(id).orElseThrow();
                bothRead.countDown();
                try {
                    allowUpdate.await();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(ex);
                }
                payment.setState(newState);
                entityManager.flush();
                return null;
            });
            return "SUCCESS";
        } catch (ObjectOptimisticLockingFailureException e) {
            return "OPTIMISTIC_LOCK_FAILED";
        }
    }

    private Long createPayment() {
        TransactionTemplate transaction =
                new TransactionTemplate(platformTransactionManager);
        return transaction.execute(status -> {

            Payment payment = new Payment();
            payment.setRequestId("REQ-" + System.nanoTime());
            payment.setAmount(new BigDecimal("500000"));
            payment.setCurrency("IRR");
            payment.setState(PaymentState.PENDING);

            repository.saveAndFlush(payment);

            return payment.getId();
        });
    }
}
