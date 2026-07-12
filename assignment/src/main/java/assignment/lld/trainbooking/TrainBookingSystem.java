package assignment.lld.trainbooking;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Facade for the IRCTC-style train booking low-level design. */
public class TrainBookingSystem {
    private final TrainSearchService trainSearchService;
    private final AvailabilityService availabilityService;
    private final BookingService bookingService;
    private final CancellationService cancellationService;

    public TrainBookingSystem(TrainRepository trainRepository,
                              InventoryRepository inventoryRepository,
                              BookingRepository bookingRepository,
                              PaymentProcessor paymentProcessor,
                              RefundProcessor refundProcessor) {
        this.trainSearchService = new TrainSearchService(trainRepository);
        this.availabilityService = new AvailabilityService(inventoryRepository);
        this.bookingService = new BookingService(bookingRepository, inventoryRepository,
                paymentProcessor, new DefaultSeatAllocationStrategy());
        this.cancellationService = new CancellationService(bookingRepository, inventoryRepository, refundProcessor);
    }

    public List<TrainJourney> searchTrains(String source, String destination, LocalDate date) {
        return trainSearchService.search(source, destination, date);
    }

    public Map<TravelClass, Integer> checkAvailability(String journeyId, Quota quota) {
        return availabilityService.checkAvailability(journeyId, quota);
    }

    public Booking bookTicket(BookingRequest request) {
        return bookingService.bookTicket(request);
    }

    public Booking cancelTicket(CancellationRequest request) {
        return cancellationService.cancel(request);
    }
}
