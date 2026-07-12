package assignment.lld.trainbooking;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BookingRequest {
    private final String userId;
    private final String journeyId;
    private final TravelClass travelClass;
    private final Quota quota;
    private final List<Passenger> passengers;
    private final BigDecimal fare;

    public BookingRequest(String userId, String journeyId, TravelClass travelClass, Quota quota,
                          List<Passenger> passengers, BigDecimal fare) {
        this.userId = userId;
        this.journeyId = journeyId;
        this.travelClass = travelClass;
        this.quota = quota;
        this.passengers = new ArrayList<Passenger>(passengers);
        this.fare = fare;
    }

    public String getUserId() {
        return userId;
    }

    public String getJourneyId() {
        return journeyId;
    }

    public TravelClass getTravelClass() {
        return travelClass;
    }

    public Quota getQuota() {
        return quota;
    }

    public List<Passenger> getPassengers() {
        return new ArrayList<Passenger>(passengers);
    }

    public BigDecimal getFare() {
        return fare;
    }
}
