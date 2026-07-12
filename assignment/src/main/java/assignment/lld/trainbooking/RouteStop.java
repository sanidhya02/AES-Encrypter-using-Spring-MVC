package assignment.lld.trainbooking;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class RouteStop {
    private final String stationCode;
    private final int sequenceNumber;
    private final int dayOffsetFromJourneyStart;
    private final LocalTime arrivalTime;
    private final LocalTime departureTime;

    public RouteStop(String stationCode, int sequenceNumber) {
        this(stationCode, sequenceNumber, 0, null, null);
    }

    public RouteStop(String stationCode, int sequenceNumber, int dayOffsetFromJourneyStart,
                     LocalTime arrivalTime, LocalTime departureTime) {
        this.stationCode = stationCode;
        this.sequenceNumber = sequenceNumber;
        this.dayOffsetFromJourneyStart = dayOffsetFromJourneyStart;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
    }

    public LocalDateTime arrivalDateTime(LocalDate journeyDate) {
        if (arrivalTime == null) {
            return null;
        }
        return LocalDateTime.of(journeyDate.plusDays(dayOffsetFromJourneyStart), arrivalTime);
    }

    public LocalDateTime departureDateTime(LocalDate journeyDate) {
        if (departureTime == null) {
            return null;
        }
        return LocalDateTime.of(journeyDate.plusDays(dayOffsetFromJourneyStart), departureTime);
    }

    public String getStationCode() {
        return stationCode;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public int getDayOffsetFromJourneyStart() {
        return dayOffsetFromJourneyStart;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }
}
