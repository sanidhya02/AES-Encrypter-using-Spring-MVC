package assignment.lld.trainbooking;

/** Seat selected for a passenger and the exact route segment it occupies. */
public class AllocatedSeat {
    private final Passenger passenger;
    private final Seat seat;
    private final JourneySegment segment;

    public AllocatedSeat(Passenger passenger, Seat seat, JourneySegment segment) {
        this.passenger = passenger;
        this.seat = seat;
        this.segment = segment;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Seat getSeat() {
        return seat;
    }

    public JourneySegment getSegment() {
        return segment;
    }
}
