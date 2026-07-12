package assignment.lld.trainbooking;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Booking {
    private final String pnr;
    private final String userId;
    private final TrainJourney journey;
    private final Quota quota;
    private final TravelClass travelClass;
    private final List<PassengerTicket> passengerTickets = new ArrayList<PassengerTicket>();
    private final BigDecimal fare;
    private BookingStatus status = BookingStatus.INITIATED;

    public Booking(String userId, TrainJourney journey, Quota quota, TravelClass travelClass, BigDecimal fare) {
        this.pnr = UUID.randomUUID().toString();
        this.userId = userId;
        this.journey = journey;
        this.quota = quota;
        this.travelClass = travelClass;
        this.fare = fare;
    }

    public void addTicket(Passenger passenger, Seat seat, JourneySegment segment) {
        passengerTickets.add(new PassengerTicket(passenger, seat, segment));
    }

    public void markConfirmed() {
        status = BookingStatus.CONFIRMED;
    }

    public void markFailed() {
        status = BookingStatus.FAILED;
    }

    public void cancelAll() {
        for (PassengerTicket ticket : passengerTickets) {
            ticket.cancel();
        }
        status = BookingStatus.CANCELLED;
    }

    public List<PassengerTicket> cancelPassengers(Set<String> passengerIds) {
        List<PassengerTicket> cancelledTickets = new ArrayList<PassengerTicket>();
        for (PassengerTicket ticket : passengerTickets) {
            if (passengerIds.contains(ticket.getPassenger().getPassengerId())
                    && ticket.getStatus() == TicketStatus.CONFIRMED) {
                ticket.cancel();
                cancelledTickets.add(ticket);
            }
        }
        if (allTicketsCancelled()) {
            status = BookingStatus.CANCELLED;
        }
        return cancelledTickets;
    }

    private boolean allTicketsCancelled() {
        for (PassengerTicket ticket : passengerTickets) {
            if (ticket.getStatus() == TicketStatus.CONFIRMED) {
                return false;
            }
        }
        return true;
    }

    public String getPnr() {
        return pnr;
    }

    public String getUserId() {
        return userId;
    }

    public TrainJourney getJourney() {
        return journey;
    }

    public Quota getQuota() {
        return quota;
    }

    public TravelClass getTravelClass() {
        return travelClass;
    }

    public List<PassengerTicket> getPassengerTickets() {
        return new ArrayList<PassengerTicket>(passengerTickets);
    }

    public BigDecimal getFare() {
        return fare;
    }

    public BookingStatus getStatus() {
        return status;
    }
}
