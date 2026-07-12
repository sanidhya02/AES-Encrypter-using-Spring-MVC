package assignment.lld.trainbooking;

public class PaymentResult {
    private final boolean successful;

    public PaymentResult(boolean successful) {
        this.successful = successful;
    }

    public boolean isSuccessful() {
        return successful;
    }
}
