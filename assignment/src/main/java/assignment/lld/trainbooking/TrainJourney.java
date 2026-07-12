package assignment.lld.trainbooking;

import java.time.LocalDate;

public class TrainJourney {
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

    public JourneySegment segmentFor(String passengerSource, String passengerDestination) {
        String resolvedSource = passengerSource == null ? source : passengerSource;
        String resolvedDestination = passengerDestination == null ? destination : passengerDestination;
        return train.segmentFor(resolvedSource, resolvedDestination, journeyDate);
    }

    public JourneySegment defaultSegment() {
        return segmentFor(source, destination);
    }

    public String getJourneyId() {
        return journeyId;
    }

    public Train getTrain() {
        return train;
    }

    public LocalDate getJourneyDate() {
        return journeyDate;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }
}
