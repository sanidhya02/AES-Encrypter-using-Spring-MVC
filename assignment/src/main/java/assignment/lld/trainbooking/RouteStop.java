package assignment.lld.trainbooking;

public class RouteStop {
    private final String stationCode;
    private final int sequenceNumber;

    public RouteStop(String stationCode, int sequenceNumber) {
        this.stationCode = stationCode;
        this.sequenceNumber = sequenceNumber;
    }

    public String getStationCode() {
        return stationCode;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }
}
