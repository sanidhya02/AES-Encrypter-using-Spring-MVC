package assignment.lld.trainbooking;

import java.util.List;

public class BookingService {
    private final BookingRepository bookingRepository;
    private final InventoryRepository inventoryRepository;
    private final PaymentProcessor paymentProcessor;
    private final SeatAllocationStrategy seatAllocationStrategy;

    public BookingService(BookingRepository bookingRepository, InventoryRepository inventoryRepository,
                          PaymentProcessor paymentProcessor, SeatAllocationStrategy seatAllocationStrategy) {
        this.bookingRepository = bookingRepository;
        this.inventoryRepository = inventoryRepository;
        this.paymentProcessor = paymentProcessor;
        this.seatAllocationStrategy = seatAllocationStrategy;
    }

    public Booking bookTicket(BookingRequest request) {
        TrainJourney journey = inventoryRepository.findJourney(request.getJourneyId());
        Booking booking = new Booking(request.getUserId(), journey, request.getQuota(),
                request.getTravelClass(), request.getFare());
        bookingRepository.save(booking);

        CoachInventory inventory = inventoryRepository.findInventory(request.getJourneyId(),
                request.getTravelClass(), request.getQuota());
        List<Seat> allocatedSeats = inventory.lockAndAllocate(request.getPassengers(), seatAllocationStrategy);
        if (allocatedSeats.isEmpty()) {
            booking.markFailed();
            return bookingRepository.save(booking);
        }

        PaymentResult payment = paymentProcessor.charge(request.getUserId(), request.getFare());
        if (!payment.isSuccessful()) {
            inventory.release(allocatedSeats);
            booking.markFailed();
            return bookingRepository.save(booking);
        }

        for (int i = 0; i < request.getPassengers().size(); i++) {
            booking.addTicket(request.getPassengers().get(i), allocatedSeats.get(i));
        }
        inventory.confirm(allocatedSeats);
        booking.markConfirmed();
        return bookingRepository.save(booking);
    }
}
