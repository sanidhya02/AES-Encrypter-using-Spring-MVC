package assignment.lld.trainbooking;

public class RefundResult {
    private final boolean successful;

    public RefundResult(boolean successful) {
        this.successful = successful;
    }

    public boolean isSuccessful() {
        return successful;
    }
}
