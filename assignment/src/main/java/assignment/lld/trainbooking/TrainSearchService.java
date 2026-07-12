package assignment.lld.trainbooking;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TrainSearchService {
    private final TrainRepository trainRepository;

    public TrainSearchService(TrainRepository trainRepository) {
        this.trainRepository = trainRepository;
    }

    public List<TrainJourney> search(String source, String destination, LocalDate date) {
        List<TrainJourney> result = new ArrayList<TrainJourney>();
        for (TrainJourney journey : trainRepository.findByDate(date)) {
            if (journey.getTrain().segmentFor(source, destination, date) != null) {
                result.add(journey);
            }
        }
        return result;
    }
}
