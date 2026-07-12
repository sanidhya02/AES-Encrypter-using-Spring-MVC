package assignment.lld.trainbooking;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InMemoryTrainRepository implements TrainRepository {
    private final List<TrainJourney> journeys = new ArrayList<TrainJourney>();

    public void add(TrainJourney journey) {
        journeys.add(journey);
    }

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
