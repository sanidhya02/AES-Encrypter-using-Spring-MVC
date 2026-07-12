# IRCTC Train Booking System - Low-Level Design

## 1. Diagram

```mermaid
classDiagram
    class TrainBookingSystem {
        -TrainSearchService trainSearchService
        -AvailabilityService availabilityService
        -BookingService bookingService
        -CancellationService cancellationService
        +searchTrains(source, destination, date) List~TrainJourney~
        +checkAvailability(trainNo, date, quota) Map~TravelClass,Integer~
        +bookTicket(request) Booking
        +cancelTicket(request) Booking
    }

    class TrainSearchService {
        -TrainRepository trainRepository
        +search(source, destination, date) List~TrainJourney~
    }

    class AvailabilityService {
        -InventoryRepository inventoryRepository
        +checkAvailability(journeyId, quota) Map~TravelClass,Integer~
    }

    class BookingService {
        -BookingRepository bookingRepository
        -InventoryRepository inventoryRepository
        -PaymentProcessor paymentProcessor
        -SeatAllocationStrategy seatAllocationStrategy
        +bookTicket(request) Booking
    }

    class CancellationService {
        -BookingRepository bookingRepository
        -InventoryRepository inventoryRepository
        -RefundProcessor refundProcessor
        +cancel(request) Booking
    }

    class Train {
        +String trainNumber
        +String name
        +List~RouteStop~ routeStops
        +segmentFor(source, destination, journeyDate) JourneySegment
    }

    class RouteStop {
        +String stationCode
        +int sequenceNumber
        +int dayOffsetFromJourneyStart
        +LocalTime arrivalTime
        +LocalTime departureTime
        +arrivalDateTime(journeyDate) LocalDateTime
        +departureDateTime(journeyDate) LocalDateTime
    }

    class JourneySegment {
        +String sourceStation
        +String destinationStation
        +int sourceSequence
        +int destinationSequence
        +LocalDateTime departureDateTime
        +LocalDateTime arrivalDateTime
        +overlaps(other) boolean
    }

    class SeatOccupancy {
        +String pnr
        +String passengerId
        +JourneySegment segment
        +blocks(requestedSegment) boolean
        +release() void
    }

    class TrainJourney {
        +String journeyId
        +Train train
        +LocalDate journeyDate
        +String source
        +String destination
        +Map~TravelClass, CoachInventory~ inventories
    }

    class CoachInventory {
        +TravelClass travelClass
        +Quota quota
        +List~Seat~ seats
        +ReentrantLock lock
        +availableSeats(segment) int
        +lockAndAllocate(passengers, segment, strategy) List~AllocatedSeat~
        +release(pnr, passengerTickets) void
    }

    class Seat {
        +String coachNumber
        +String seatNumber
        +BerthType berthType
        +List~SeatOccupancy~ occupancies
        +SeatStatus status
        +isAvailableFor(segment) boolean
        +lock() void
        +confirm(pnr, passengerId, segment) void
        +release(pnr, passengerId) void
    }

    class Booking {
        +String pnr
        +User user
        +TrainJourney journey
        +Quota quota
        +BookingStatus status
        +List~PassengerTicket~ passengerTickets
        +Money fare
        +markConfirmed()
        +markFailed()
        +cancelAll()
        +cancelPassengers(ids)
    }

    class Passenger {
        +String passengerId
        +String name
        +int age
        +Gender gender
        +BerthPreference berthPreference
    }

    class PassengerTicket {
        +Passenger passenger
        +Seat allocatedSeat
        +TicketStatus status
        +cancel() void
    }

    class PaymentProcessor {
        <<interface>>
        +charge(userId, amount) PaymentResult
    }

    class RefundProcessor {
        <<interface>>
        +refund(pnr, amount) RefundResult
    }

    class SeatAllocationStrategy {
        <<interface>>
        +allocate(availableSeats, passengers) List~Seat~
    }

    class DefaultSeatAllocationStrategy

    class BookingStatus {
        <<enumeration>>
        INITIATED
        CONFIRMED
        FAILED
        CANCELLED
    }

    class Quota {
        <<enumeration>>
        GENERAL
        TATKAL
    }

    class TravelClass {
        <<enumeration>>
        FIRST_AC
        SECOND_AC
        THIRD_AC
        SLEEPER
    }

    TrainBookingSystem --> TrainSearchService
    TrainBookingSystem --> AvailabilityService
    TrainBookingSystem --> BookingService
    TrainBookingSystem --> CancellationService
    TrainSearchService --> Train
    TrainJourney --> Train
    Train --> RouteStop
    Train --> JourneySegment
    Seat --> SeatOccupancy
    SeatOccupancy --> JourneySegment
    TrainJourney --> CoachInventory
    CoachInventory --> Seat
    BookingService --> Booking
    BookingService --> CoachInventory
    BookingService --> PaymentProcessor
    BookingService --> SeatAllocationStrategy
    CancellationService --> Booking
    CancellationService --> RefundProcessor
    Booking --> PassengerTicket
    PassengerTicket --> Passenger
    PassengerTicket --> Seat
    DefaultSeatAllocationStrategy ..|> SeatAllocationStrategy
```

## 2. Requirements Mapping

### Primary Capabilities
- **Search trains:** `TrainSearchService` filters journeys by source, destination, and date.
- **Check availability:** `AvailabilityService` returns available seat counts by class and quota.
- **Book ticket:** `BookingService` creates an `INITIATED` booking, atomically locks inventory, allocates seats, charges payment, and confirms tickets.
- **Cancel ticket:** `CancellationService` supports full or passenger-level cancellation and releases seats for refund processing.

### Rules & Transitions
- **Inventory locking:** each `CoachInventory` owns a `ReentrantLock`; allocation and release occur inside the lock. Availability is checked for the requested source-to-destination `JourneySegment`, not for the whole train journey.
- **Booking status:** `INITIATED -> CONFIRMED`, `INITIATED -> FAILED`, and `CONFIRMED -> CANCELLED`.
- **Quota allocation:** inventory is partitioned by `Quota` (`GENERAL`, `TATKAL`) and `TravelClass`.
- **Trips longer than 24 hours:** `RouteStop.dayOffsetFromJourneyStart` resolves arrival/departure times against the journey date, so a stop at `00:30` on day 2 is distinct from `00:30` on day 0. Seats are released segment-by-segment at cancellation and can be reused for non-overlapping later segments.

### Scope Boundaries
- **In scope:** domain model, state transitions, seat allocation, concurrency-safety strategy, and extension interfaces.
- **Out of scope:** UI, database engine, real payment integration, external notification services, and surge pricing.

## 3. Java Implementation Location

The reference Java implementation is split by class under `assignment/src/main/java/assignment/lld/trainbooking/`, with `TrainBookingSystem.java` as the facade entry point.
