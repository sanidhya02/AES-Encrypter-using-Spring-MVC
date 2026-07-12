package assignment.lld.trainbooking;

public class Seat {
    private final String coachNumber;
    private final String seatNumber;
    private final BerthType berthType;
    private SeatStatus status = SeatStatus.AVAILABLE;

    public Seat(String coachNumber, String seatNumber, BerthType berthType) {
        this.coachNumber = coachNumber;
        this.seatNumber = seatNumber;
        this.berthType = berthType;
    }

    public void lock() {
        if (status != SeatStatus.AVAILABLE) {
            throw new IllegalStateException("Seat is not available: " + coachNumber + "-" + seatNumber);
        }
        status = SeatStatus.LOCKED;
    }

    public void confirm() {
        if (status != SeatStatus.LOCKED) {
            throw new IllegalStateException("Seat must be locked before confirmation");
        }
        status = SeatStatus.BOOKED;
    }

    public void release() {
        status = SeatStatus.AVAILABLE;
    }

    public BerthType getBerthType() {
        return berthType;
    }

    public String getCoachNumber() {
        return coachNumber;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public SeatStatus getStatus() {
        return status;
    }
}
