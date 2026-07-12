package assignment.lld.trainbooking;

import java.time.LocalDateTime;

/** Represents the passenger's source-to-destination slice of a train's route. */
public class JourneySegment {
    private final String sourceStation;
    private final String destinationStation;
    private final int sourceSequence;
    private final int destinationSequence;
    private final LocalDateTime departureDateTime;
    private final LocalDateTime arrivalDateTime;

    public JourneySegment(String sourceStation, String destinationStation, int sourceSequence, int destinationSequence,
                          LocalDateTime departureDateTime, LocalDateTime arrivalDateTime) {
        if (destinationSequence <= sourceSequence) {
            throw new IllegalArgumentException("Destination must come after source on the route");
        }
        this.sourceStation = sourceStation;
        this.destinationStation = destinationStation;
        this.sourceSequence = sourceSequence;
        this.destinationSequence = destinationSequence;
        this.departureDateTime = departureDateTime;
        this.arrivalDateTime = arrivalDateTime;
    }

    public boolean overlaps(JourneySegment other) {
        return sourceSequence < other.destinationSequence && other.sourceSequence < destinationSequence;
    }

    public String getSourceStation() {
        return sourceStation;
    }

    public String getDestinationStation() {
        return destinationStation;
    }

    public int getSourceSequence() {
        return sourceSequence;
    }

    public int getDestinationSequence() {
        return destinationSequence;
    }

    public LocalDateTime getDepartureDateTime() {
        return departureDateTime;
    }

    public LocalDateTime getArrivalDateTime() {
        return arrivalDateTime;
    }
}
