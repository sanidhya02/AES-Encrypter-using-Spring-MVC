package assignment.lld.trainbooking;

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
        int sourceIndex = -1;
        int destinationIndex = -1;
        for (int i = 0; i < routeStops.size(); i++) {
            if (routeStops.get(i).getStationCode().equals(source)) {
                sourceIndex = i;
            }
            if (routeStops.get(i).getStationCode().equals(destination)) {
                destinationIndex = i;
            }
        }
        return sourceIndex >= 0 && destinationIndex > sourceIndex;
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
