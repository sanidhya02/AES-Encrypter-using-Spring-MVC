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

        List<PassengerTicket> ticketsToRelease;
        if (request.isFullCancellation()) {
            ticketsToRelease = new ArrayList<PassengerTicket>();
            for (PassengerTicket ticket : booking.getPassengerTickets()) {
                if (ticket.getStatus() == TicketStatus.CONFIRMED) {
                    ticketsToRelease.add(ticket);
                }
            }
            booking.cancelAll();
        } else {
            ticketsToRelease = booking.cancelPassengers(request.getPassengerIds());
        }

        CoachInventory inventory = inventoryRepository.findInventory(booking.getJourney().getJourneyId(),
                booking.getTravelClass(), booking.getQuota());
        inventory.release(booking.getPnr(), ticketsToRelease);
        refundProcessor.refund(booking.getPnr(), booking.getFare());
        return bookingRepository.save(booking);
    }
}
