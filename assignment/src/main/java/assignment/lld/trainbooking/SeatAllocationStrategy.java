package assignment.lld.trainbooking;

import java.util.List;

public interface SeatAllocationStrategy {
    List<Seat> allocate(List<Seat> availableSeats, List<Passenger> passengers);
}
