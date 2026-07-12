package assignment.lld.trainbooking;

import java.math.BigDecimal;

public interface PaymentProcessor {
    PaymentResult charge(String userId, BigDecimal amount);
}
