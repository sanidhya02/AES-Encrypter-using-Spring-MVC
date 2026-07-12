package assignment.lld.trainbooking;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DefaultSeatAllocationStrategy implements SeatAllocationStrategy {
    public List<Seat> allocate(List<Seat> availableSeats, List<Passenger> passengers) {
        List<Seat> selected = new ArrayList<Seat>();
        Set<Seat> used = new HashSet<Seat>();
        for (Passenger passenger : passengers) {
            Seat preferredSeat = findPreferredSeat(availableSeats, used, passenger.getBerthPreference());
            selected.add(preferredSeat);
            used.add(preferredSeat);
        }
        return selected;
    }

    private Seat findPreferredSeat(List<Seat> availableSeats, Set<Seat> used, BerthPreference preference) {
        for (Seat seat : availableSeats) {
            if (!used.contains(seat) && matchesPreference(seat, preference)) {
                return seat;
            }
        }
        for (Seat seat : availableSeats) {
            if (!used.contains(seat)) {
                return seat;
            }
        }
        throw new IllegalStateException("No seat available for allocation");
    }

    private boolean matchesPreference(Seat seat, BerthPreference preference) {
        return preference == BerthPreference.NO_PREFERENCE || seat.getBerthType().name().equals(preference.name());
    }
}
