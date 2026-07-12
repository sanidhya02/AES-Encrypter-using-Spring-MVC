package assignment.lld.trainbooking;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryBookingRepository implements BookingRepository {
    private final Map<String, Booking> bookings = new ConcurrentHashMap<String, Booking>();

    public Booking save(Booking booking) {
        bookings.put(booking.getPnr(), booking);
        return booking;
    }

    public Booking findByPnr(String pnr) {
        return bookings.get(pnr);
    }
}
