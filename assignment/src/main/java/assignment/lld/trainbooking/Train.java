package assignment.lld.trainbooking;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Train {
    private final String trainNumber;
    private final String name;
    private final List<RouteStop> routeStops;

    public Train(String trainNumber, String name, List<RouteStop> routeStops) {
        this.trainNumber = trainNumber;
        this.name = name;
        this.routeStops = new ArrayList<RouteStop>(routeStops);
    }

    public boolean serves(String source, String destination) {
        RouteStop sourceStop = findStop(source);
        RouteStop destinationStop = findStop(destination);
        return sourceStop != null && destinationStop != null
                && destinationStop.getSequenceNumber() > sourceStop.getSequenceNumber();
    }

    public JourneySegment segmentFor(String source, String destination, LocalDate journeyDate) {
        RouteStop sourceStop = findStop(source);
        RouteStop destinationStop = findStop(destination);
        if (sourceStop == null || destinationStop == null
                || destinationStop.getSequenceNumber() <= sourceStop.getSequenceNumber()) {
            return null;
        }

        LocalDateTime departure = sourceStop.departureDateTime(journeyDate);
        LocalDateTime arrival = destinationStop.arrivalDateTime(journeyDate);
        return new JourneySegment(source, destination, sourceStop.getSequenceNumber(),
                destinationStop.getSequenceNumber(), departure, arrival);
    }

    private RouteStop findStop(String stationCode) {
        for (RouteStop stop : routeStops) {
            if (stop.getStationCode().equals(stationCode)) {
                return stop;
            }
        }
        return null;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public String getName() {
        return name;
    }

    public List<RouteStop> getRouteStops() {
        return new ArrayList<RouteStop>(routeStops);
    }
}
