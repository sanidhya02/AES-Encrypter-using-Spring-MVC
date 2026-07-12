package assignment.lld.trainbooking;

/** Tracks a confirmed seat occupancy for only the route segment held by one passenger. */
public class SeatOccupancy {
    private final String pnr;
    private final String passengerId;
    private final JourneySegment segment;
    private boolean active = true;

    public SeatOccupancy(String pnr, String passengerId, JourneySegment segment) {
        this.pnr = pnr;
        this.passengerId = passengerId;
        this.segment = segment;
    }

    public boolean blocks(JourneySegment requestedSegment) {
        return active && segment.overlaps(requestedSegment);
    }

    public boolean belongsTo(String bookingPnr, String bookingPassengerId) {
        return active && pnr.equals(bookingPnr) && passengerId.equals(bookingPassengerId);
    }

    public void release() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }
}
