package assignment.lld.trainbooking;

public class PassengerTicket {
    private final Passenger passenger;
    private final Seat allocatedSeat;
    private final JourneySegment segment;
    private TicketStatus status = TicketStatus.CONFIRMED;

    public PassengerTicket(Passenger passenger, Seat allocatedSeat, JourneySegment segment) {
        this.passenger = passenger;
        this.allocatedSeat = allocatedSeat;
        this.segment = segment;
    }

    public void cancel() {
        status = TicketStatus.CANCELLED;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Seat getAllocatedSeat() {
        return allocatedSeat;
    }

    public JourneySegment getSegment() {
        return segment;
    }

    public TicketStatus getStatus() {
        return status;
    }
}
