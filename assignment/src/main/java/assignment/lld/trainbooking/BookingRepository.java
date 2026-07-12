package assignment.lld.trainbooking;

public interface BookingRepository {
    Booking save(Booking booking);

    Booking findByPnr(String pnr);
}
