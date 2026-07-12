package assignment.lld.trainbooking;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Seat {
    private final String coachNumber;
    private final String seatNumber;
    private final BerthType berthType;
    private final List<SeatOccupancy> occupancies = new ArrayList<SeatOccupancy>();
    private SeatStatus status = SeatStatus.AVAILABLE;

    public Seat(String coachNumber, String seatNumber, BerthType berthType) {
        this.coachNumber = coachNumber;
        this.seatNumber = seatNumber;
        this.berthType = berthType;
    }

    public boolean isAvailableFor(JourneySegment requestedSegment) {
        pruneReleasedOccupancies();
        for (SeatOccupancy occupancy : occupancies) {
            if (occupancy.blocks(requestedSegment)) {
                return false;
            }
        }
        return status != SeatStatus.LOCKED;
    }

    public void lock() {
        if (status == SeatStatus.LOCKED) {
            throw new IllegalStateException("Seat is already locked: " + coachNumber + "-" + seatNumber);
        }
        status = SeatStatus.LOCKED;
    }

    public void confirm(String pnr, String passengerId, JourneySegment segment) {
        if (status != SeatStatus.LOCKED) {
            throw new IllegalStateException("Seat must be locked before confirmation");
        }
        occupancies.add(new SeatOccupancy(pnr, passengerId, segment));
        status = occupancies.isEmpty() ? SeatStatus.AVAILABLE : SeatStatus.BOOKED;
    }

    public void release(String pnr, String passengerId) {
        for (SeatOccupancy occupancy : occupancies) {
            if (occupancy.belongsTo(pnr, passengerId)) {
                occupancy.release();
            }
        }
        pruneReleasedOccupancies();
        status = occupancies.isEmpty() ? SeatStatus.AVAILABLE : SeatStatus.BOOKED;
    }

    public void releaseLock() {
        if (status == SeatStatus.LOCKED) {
            status = occupancies.isEmpty() ? SeatStatus.AVAILABLE : SeatStatus.BOOKED;
        }
    }

    private void pruneReleasedOccupancies() {
        for (Iterator<SeatOccupancy> iterator = occupancies.iterator(); iterator.hasNext();) {
            SeatOccupancy occupancy = iterator.next();
            if (!occupancy.isActive()) {
                iterator.remove();
            }
        }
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
