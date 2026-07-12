package assignment.lld.trainbooking;

import java.time.LocalDate;
import java.util.List;

public interface TrainRepository {
    List<TrainJourney> findByDate(LocalDate date);
}
