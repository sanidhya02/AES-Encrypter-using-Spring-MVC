package assignment.lld.trainbooking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Reference low-level design implementation for an IRCTC-style train booking system.
 * The classes are nested to keep the interview sample compact and easy to copy.
 */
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

    public enum BookingStatus { INITIATED, CONFIRMED, FAILED, CANCELLED }
    public enum TicketStatus { CONFIRMED, CANCELLED }
    public enum SeatStatus { AVAILABLE, LOCKED, BOOKED }
    public enum Quota { GENERAL, TATKAL }
    public enum TravelClass { FIRST_AC, SECOND_AC, THIRD_AC, SLEEPER }
    public enum BerthType { LOWER, MIDDLE, UPPER, SIDE_LOWER, SIDE_UPPER }
    public enum BerthPreference { NO_PREFERENCE, LOWER, MIDDLE, UPPER, SIDE_LOWER, SIDE_UPPER }
    public enum Gender { MALE, FEMALE, OTHER }

    public static final class Train {
        private final String trainNumber;
        private final String name;
        private final List<RouteStop> routeStops;

        public Train(String trainNumber, String name, List<RouteStop> routeStops) {
            this.trainNumber = trainNumber;
            this.name = name;
            this.routeStops = new ArrayList<RouteStop>(routeStops);
        }

        public boolean serves(String source, String destination) {
            int sourceIndex = -1;
            int destinationIndex = -1;
            for (int i = 0; i < routeStops.size(); i++) {
                if (routeStops.get(i).stationCode.equals(source)) {
                    sourceIndex = i;
                }
                if (routeStops.get(i).stationCode.equals(destination)) {
                    destinationIndex = i;
                }
            }
            return sourceIndex >= 0 && destinationIndex > sourceIndex;
        }

        public String getTrainNumber() { return trainNumber; }
        public String getName() { return name; }
    }

    public static final class RouteStop {
        private final String stationCode;
        private final int sequenceNumber;

        public RouteStop(String stationCode, int sequenceNumber) {
            this.stationCode = stationCode;
            this.sequenceNumber = sequenceNumber;
        }
    }

    public static final class TrainJourney {
        private final String journeyId;
        private final Train train;
        private final LocalDate journeyDate;
        private final String source;
        private final String destination;

        public TrainJourney(String journeyId, Train train, LocalDate journeyDate, String source, String destination) {
            this.journeyId = journeyId;
            this.train = train;
            this.journeyDate = journeyDate;
            this.source = source;
            this.destination = destination;
        }

        public String getJourneyId() { return journeyId; }
        public Train getTrain() { return train; }
        public LocalDate getJourneyDate() { return journeyDate; }
        public String getSource() { return source; }
        public String getDestination() { return destination; }
    }

    public static final class CoachInventory {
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
                    if (seat.status == SeatStatus.AVAILABLE) {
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
                    if (seat.status == SeatStatus.AVAILABLE) {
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

        public String getJourneyId() { return journeyId; }
        public TravelClass getTravelClass() { return travelClass; }
        public Quota getQuota() { return quota; }
    }

    public static final class Seat {
        private final String coachNumber;
        private final String seatNumber;
        private final BerthType berthType;
        private SeatStatus status = SeatStatus.AVAILABLE;

        public Seat(String coachNumber, String seatNumber, BerthType berthType) {
            this.coachNumber = coachNumber;
            this.seatNumber = seatNumber;
            this.berthType = berthType;
        }

        public void lock() {
            if (status != SeatStatus.AVAILABLE) {
                throw new IllegalStateException("Seat is not available: " + coachNumber + "-" + seatNumber);
            }
            status = SeatStatus.LOCKED;
        }

        public void confirm() {
            if (status != SeatStatus.LOCKED) {
                throw new IllegalStateException("Seat must be locked before confirmation");
            }
            status = SeatStatus.BOOKED;
        }

        public void release() {
            status = SeatStatus.AVAILABLE;
        }

        public BerthType getBerthType() { return berthType; }
        public String getCoachNumber() { return coachNumber; }
        public String getSeatNumber() { return seatNumber; }
    }

    public static final class Booking {
        private final String pnr;
        private final String userId;
        private final TrainJourney journey;
        private final Quota quota;
        private final TravelClass travelClass;
        private final List<PassengerTicket> passengerTickets = new ArrayList<PassengerTicket>();
        private final BigDecimal fare;
        private BookingStatus status = BookingStatus.INITIATED;

        public Booking(String userId, TrainJourney journey, Quota quota, TravelClass travelClass, BigDecimal fare) {
            this.pnr = UUID.randomUUID().toString();
            this.userId = userId;
            this.journey = journey;
            this.quota = quota;
            this.travelClass = travelClass;
            this.fare = fare;
        }

        public void addTicket(Passenger passenger, Seat seat) {
            passengerTickets.add(new PassengerTicket(passenger, seat));
        }

        public void markConfirmed() { status = BookingStatus.CONFIRMED; }
        public void markFailed() { status = BookingStatus.FAILED; }
        public void cancelAll() {
            for (PassengerTicket ticket : passengerTickets) {
                ticket.cancel();
            }
            status = BookingStatus.CANCELLED;
        }

        public List<Seat> cancelPassengers(Set<String> passengerIds) {
            List<Seat> releasedSeats = new ArrayList<Seat>();
            for (PassengerTicket ticket : passengerTickets) {
                if (passengerIds.contains(ticket.getPassenger().getPassengerId()) && ticket.getStatus() == TicketStatus.CONFIRMED) {
                    ticket.cancel();
                    releasedSeats.add(ticket.getAllocatedSeat());
                }
            }
            if (allTicketsCancelled()) {
                status = BookingStatus.CANCELLED;
            }
            return releasedSeats;
        }

        private boolean allTicketsCancelled() {
            for (PassengerTicket ticket : passengerTickets) {
                if (ticket.getStatus() == TicketStatus.CONFIRMED) {
                    return false;
                }
            }
            return true;
        }

        public String getPnr() { return pnr; }
        public String getUserId() { return userId; }
        public TrainJourney getJourney() { return journey; }
        public Quota getQuota() { return quota; }
        public TravelClass getTravelClass() { return travelClass; }
        public List<PassengerTicket> getPassengerTickets() { return new ArrayList<PassengerTicket>(passengerTickets); }
        public BigDecimal getFare() { return fare; }
        public BookingStatus getStatus() { return status; }
    }

    public static final class Passenger {
        private final String passengerId;
        private final String name;
        private final int age;
        private final Gender gender;
        private final BerthPreference berthPreference;

        public Passenger(String passengerId, String name, int age, Gender gender, BerthPreference berthPreference) {
            this.passengerId = passengerId;
            this.name = name;
            this.age = age;
            this.gender = gender;
            this.berthPreference = berthPreference;
        }

        public String getPassengerId() { return passengerId; }
        public BerthPreference getBerthPreference() { return berthPreference; }
    }

    public static final class PassengerTicket {
        private final Passenger passenger;
        private final Seat allocatedSeat;
        private TicketStatus status = TicketStatus.CONFIRMED;

        public PassengerTicket(Passenger passenger, Seat allocatedSeat) {
            this.passenger = passenger;
            this.allocatedSeat = allocatedSeat;
        }

        public void cancel() { status = TicketStatus.CANCELLED; }
        public Passenger getPassenger() { return passenger; }
        public Seat getAllocatedSeat() { return allocatedSeat; }
        public TicketStatus getStatus() { return status; }
    }

    public interface PaymentProcessor {
        PaymentResult charge(String userId, BigDecimal amount);
    }

    public interface RefundProcessor {
        RefundResult refund(String pnr, BigDecimal amount);
    }

    public interface SeatAllocationStrategy {
        List<Seat> allocate(List<Seat> availableSeats, List<Passenger> passengers);
    }

    public static final class DefaultSeatAllocationStrategy implements SeatAllocationStrategy {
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

    public static final class BookingService {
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

            CoachInventory inventory = inventoryRepository.findInventory(request.getJourneyId(), request.getTravelClass(), request.getQuota());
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

    public static final class CancellationService {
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

    public static final class TrainSearchService {
        private final TrainRepository trainRepository;

        public TrainSearchService(TrainRepository trainRepository) {
            this.trainRepository = trainRepository;
        }

        public List<TrainJourney> search(String source, String destination, LocalDate date) {
            List<TrainJourney> result = new ArrayList<TrainJourney>();
            for (TrainJourney journey : trainRepository.findByDate(date)) {
                if (journey.getTrain().serves(source, destination)) {
                    result.add(journey);
                }
            }
            return result;
        }
    }

    public static final class AvailabilityService {
        private final InventoryRepository inventoryRepository;

        public AvailabilityService(InventoryRepository inventoryRepository) {
            this.inventoryRepository = inventoryRepository;
        }

        public Map<TravelClass, Integer> checkAvailability(String journeyId, Quota quota) {
            Map<TravelClass, Integer> availability = new EnumMap<TravelClass, Integer>(TravelClass.class);
            for (CoachInventory inventory : inventoryRepository.findByJourneyAndQuota(journeyId, quota)) {
                availability.put(inventory.getTravelClass(), inventory.availableSeats());
            }
            return availability;
        }
    }

    public interface TrainRepository {
        List<TrainJourney> findByDate(LocalDate date);
    }

    public interface InventoryRepository {
        TrainJourney findJourney(String journeyId);
        CoachInventory findInventory(String journeyId, TravelClass travelClass, Quota quota);
        List<CoachInventory> findByJourneyAndQuota(String journeyId, Quota quota);
    }

    public interface BookingRepository {
        Booking save(Booking booking);
        Booking findByPnr(String pnr);
    }

    public static final class InMemoryTrainRepository implements TrainRepository {
        private final List<TrainJourney> journeys = new ArrayList<TrainJourney>();

        public void add(TrainJourney journey) { journeys.add(journey); }

        public List<TrainJourney> findByDate(LocalDate date) {
            List<TrainJourney> result = new ArrayList<TrainJourney>();
            for (TrainJourney journey : journeys) {
                if (journey.getJourneyDate().equals(date)) {
                    result.add(journey);
                }
            }
            return result;
        }
    }

    public static final class InMemoryInventoryRepository implements InventoryRepository {
        private final Map<String, TrainJourney> journeys = new ConcurrentHashMap<String, TrainJourney>();
        private final Map<String, CoachInventory> inventories = new ConcurrentHashMap<String, CoachInventory>();

        public void addJourney(TrainJourney journey) { journeys.put(journey.getJourneyId(), journey); }
        public void addInventory(CoachInventory inventory) { inventories.put(key(inventory.getJourneyId(), inventory.getTravelClass(), inventory.getQuota()), inventory); }

        public TrainJourney findJourney(String journeyId) { return journeys.get(journeyId); }

        public CoachInventory findInventory(String journeyId, TravelClass travelClass, Quota quota) {
            return inventories.get(key(journeyId, travelClass, quota));
        }

        public List<CoachInventory> findByJourneyAndQuota(String journeyId, Quota quota) {
            List<CoachInventory> result = new ArrayList<CoachInventory>();
            for (CoachInventory inventory : inventories.values()) {
                if (inventory.getJourneyId().equals(journeyId) && inventory.getQuota() == quota) {
                    result.add(inventory);
                }
            }
            return result;
        }

        private String key(String journeyId, TravelClass travelClass, Quota quota) {
            return journeyId + ":" + travelClass + ":" + quota;
        }
    }

    public static final class InMemoryBookingRepository implements BookingRepository {
        private final Map<String, Booking> bookings = new ConcurrentHashMap<String, Booking>();

        public Booking save(Booking booking) {
            bookings.put(booking.getPnr(), booking);
            return booking;
        }

        public Booking findByPnr(String pnr) { return bookings.get(pnr); }
    }

    public static final class BookingRequest {
        private final String userId;
        private final String journeyId;
        private final TravelClass travelClass;
        private final Quota quota;
        private final List<Passenger> passengers;
        private final BigDecimal fare;

        public BookingRequest(String userId, String journeyId, TravelClass travelClass, Quota quota,
                              List<Passenger> passengers, BigDecimal fare) {
            this.userId = userId;
            this.journeyId = journeyId;
            this.travelClass = travelClass;
            this.quota = quota;
            this.passengers = new ArrayList<Passenger>(passengers);
            this.fare = fare;
        }

        public String getUserId() { return userId; }
        public String getJourneyId() { return journeyId; }
        public TravelClass getTravelClass() { return travelClass; }
        public Quota getQuota() { return quota; }
        public List<Passenger> getPassengers() { return new ArrayList<Passenger>(passengers); }
        public BigDecimal getFare() { return fare; }
    }

    public static final class CancellationRequest {
        private final String pnr;
        private final Set<String> passengerIds;

        public CancellationRequest(String pnr, Set<String> passengerIds) {
            this.pnr = pnr;
            this.passengerIds = new HashSet<String>(passengerIds);
        }

        public static CancellationRequest full(String pnr) {
            return new CancellationRequest(pnr, Collections.<String>emptySet());
        }

        public boolean isFullCancellation() { return passengerIds.isEmpty(); }
        public String getPnr() { return pnr; }
        public Set<String> getPassengerIds() { return new HashSet<String>(passengerIds); }
    }

    public static final class PaymentResult {
        private final boolean successful;

        public PaymentResult(boolean successful) { this.successful = successful; }
        public boolean isSuccessful() { return successful; }
    }

    public static final class RefundResult {
        private final boolean successful;

        public RefundResult(boolean successful) { this.successful = successful; }
        public boolean isSuccessful() { return successful; }
    }
}
