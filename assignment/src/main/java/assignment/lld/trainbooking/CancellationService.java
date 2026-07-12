package assignment.lld.trainbooking;

import java.util.ArrayList;
import java.util.List;

public class CancellationService {
    private final BookingRepository bookingRepository;
    private final InventoryRepository inventoryRepository;
    private final RefundProcessor refundProcessor;

    public CancellationService(BookingRepository bookingRepository, InventoryRepository inventoryRepository,
                               RefundProcessor refundProcessor) {
        this.bookingRepository = bookingRepository;
        this.inventoryRepository = inventoryRepository;
        this.refundProcessor = refundProcessor;
    }

    public Booking cancel(CancellationRequest request) {
        Booking booking = bookingRepository.findByPnr(request.getPnr());
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed bookings can be cancelled");
        }

        List<Seat> seatsToRelease;
        if (request.isFullCancellation()) {
            seatsToRelease = new ArrayList<Seat>();
            for (PassengerTicket ticket : booking.getPassengerTickets()) {
                seatsToRelease.add(ticket.getAllocatedSeat());
            }
            booking.cancelAll();
        } else {
            seatsToRelease = booking.cancelPassengers(request.getPassengerIds());
        }

        CoachInventory inventory = inventoryRepository.findInventory(booking.getJourney().getJourneyId(),
                booking.getTravelClass(), booking.getQuota());
        inventory.release(seatsToRelease);
        refundProcessor.refund(booking.getPnr(), booking.getFare());
        return bookingRepository.save(booking);
    }
}
