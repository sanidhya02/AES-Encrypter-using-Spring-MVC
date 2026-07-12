package assignment.lld.trainbooking;

import java.util.List;

public interface InventoryRepository {
    TrainJourney findJourney(String journeyId);

    CoachInventory findInventory(String journeyId, TravelClass travelClass, Quota quota);

    List<CoachInventory> findByJourneyAndQuota(String journeyId, Quota quota);
}
