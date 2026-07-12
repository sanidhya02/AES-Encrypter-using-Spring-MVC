package assignment.lld.trainbooking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class CoachInventory {
    private final String journeyId;
    private final TravelClass travelClass;
    private final Quota quota;
    private final List<Seat> seats;
    private final ReentrantLock lock = new ReentrantLock();

    public CoachInventory(String journeyId, TravelClass travelClass, Quota quota, List<Seat> seats) {
        this.journeyId = journeyId;
        this.travelClass = travelClass;
        this.quota = quota;
        this.seats = new ArrayList<Seat>(seats);
    }

    public int availableSeats() {
        lock.lock();
        try {
            int count = 0;
            for (Seat seat : seats) {
                if (seat.getStatus() == SeatStatus.AVAILABLE) {
                    count++;
                }
            }
            return count;
        } finally {
            lock.unlock();
        }
    }

    public List<Seat> lockAndAllocate(List<Passenger> passengers, SeatAllocationStrategy strategy) {
        lock.lock();
        try {
            List<Seat> available = new ArrayList<Seat>();
            for (Seat seat : seats) {
                if (seat.getStatus() == SeatStatus.AVAILABLE) {
                    available.add(seat);
                }
            }
            if (available.size() < passengers.size()) {
                return Collections.emptyList();
            }
            List<Seat> selected = strategy.allocate(available, passengers);
            for (Seat seat : selected) {
                seat.lock();
            }
            return selected;
        } finally {
            lock.unlock();
        }
    }

    public void confirm(List<Seat> allocatedSeats) {
        lock.lock();
        try {
            for (Seat seat : allocatedSeats) {
                seat.confirm();
            }
        } finally {
            lock.unlock();
        }
    }

    public void release(List<Seat> allocatedSeats) {
        lock.lock();
        try {
            for (Seat seat : allocatedSeats) {
                seat.release();
            }
        } finally {
            lock.unlock();
        }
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
}
