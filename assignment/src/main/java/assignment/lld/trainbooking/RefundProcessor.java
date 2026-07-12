package assignment.lld.trainbooking;

import java.math.BigDecimal;

public interface RefundProcessor {
    RefundResult refund(String pnr, BigDecimal amount);
}
