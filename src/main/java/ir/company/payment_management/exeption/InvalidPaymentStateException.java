package ir.company.payment_management.exeption;

public class InvalidPaymentStateException extends RuntimeException{
    public InvalidPaymentStateException(String message) {
        super(message);
    }
}
