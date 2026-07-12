package assignment.lld.trainbooking;

public class PassengerTicket {
    private final Passenger passenger;
    private final Seat allocatedSeat;
    private TicketStatus status = TicketStatus.CONFIRMED;

    public PassengerTicket(Passenger passenger, Seat allocatedSeat) {
        this.passenger = passenger;
        this.allocatedSeat = allocatedSeat;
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

    public TicketStatus getStatus() {
        return status;
    }
}
