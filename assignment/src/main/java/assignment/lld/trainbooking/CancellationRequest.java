package assignment.lld.trainbooking;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class CancellationRequest {
    private final String pnr;
    private final Set<String> passengerIds;

    public CancellationRequest(String pnr, Set<String> passengerIds) {
        this.pnr = pnr;
        this.passengerIds = new HashSet<String>(passengerIds);
    }

    public static CancellationRequest full(String pnr) {
        return new CancellationRequest(pnr, Collections.<String>emptySet());
    }

    public boolean isFullCancellation() {
        return passengerIds.isEmpty();
    }

    public String getPnr() {
        return pnr;
    }

    public Set<String> getPassengerIds() {
        return new HashSet<String>(passengerIds);
    }
}
