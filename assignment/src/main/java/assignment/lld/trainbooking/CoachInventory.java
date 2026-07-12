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

    public int availableSeats(JourneySegment segment) {
        lock.lock();
        try {
            int count = 0;
            for (Seat seat : seats) {
                if (seat.isAvailableFor(segment)) {
                    count++;
                }
            }
            return count;
        } finally {
            lock.unlock();
        }
    }

    public List<AllocatedSeat> lockAndAllocate(List<Passenger> passengers, JourneySegment segment,
                                               SeatAllocationStrategy strategy) {
        lock.lock();
        try {
            List<Seat> available = new ArrayList<Seat>();
            for (Seat seat : seats) {
                if (seat.isAvailableFor(segment)) {
                    available.add(seat);
                }
            }
            if (available.size() < passengers.size()) {
                return Collections.emptyList();
            }
            List<Seat> selected = strategy.allocate(available, passengers);
            List<AllocatedSeat> allocations = new ArrayList<AllocatedSeat>();
            for (int i = 0; i < selected.size(); i++) {
                Seat seat = selected.get(i);
                seat.lock();
                allocations.add(new AllocatedSeat(passengers.get(i), seat, segment));
            }
            return allocations;
        } finally {
            lock.unlock();
        }
    }

    public void confirm(String pnr, List<AllocatedSeat> allocatedSeats) {
        lock.lock();
        try {
            for (AllocatedSeat allocatedSeat : allocatedSeats) {
                allocatedSeat.getSeat().confirm(pnr, allocatedSeat.getPassenger().getPassengerId(),
                        allocatedSeat.getSegment());
            }
        } finally {
            lock.unlock();
        }
    }

    public void releaseLocks(List<AllocatedSeat> allocatedSeats) {
        lock.lock();
        try {
            for (AllocatedSeat allocatedSeat : allocatedSeats) {
                allocatedSeat.getSeat().releaseLock();
            }
        } finally {
            lock.unlock();
        }
    }

    public void release(String pnr, List<PassengerTicket> passengerTickets) {
        lock.lock();
        try {
            for (PassengerTicket ticket : passengerTickets) {
                ticket.getAllocatedSeat().release(pnr, ticket.getPassenger().getPassengerId());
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
