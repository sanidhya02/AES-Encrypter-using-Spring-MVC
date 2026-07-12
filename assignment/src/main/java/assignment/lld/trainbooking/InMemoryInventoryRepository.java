package assignment.lld.trainbooking;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryInventoryRepository implements InventoryRepository {
    private final Map<String, TrainJourney> journeys = new ConcurrentHashMap<String, TrainJourney>();
    private final Map<String, CoachInventory> inventories = new ConcurrentHashMap<String, CoachInventory>();

    public void addJourney(TrainJourney journey) {
        journeys.put(journey.getJourneyId(), journey);
    }

    public void addInventory(CoachInventory inventory) {
        inventories.put(key(inventory.getJourneyId(), inventory.getTravelClass(), inventory.getQuota()), inventory);
    }

    public TrainJourney findJourney(String journeyId) {
        return journeys.get(journeyId);
    }

    public CoachInventory findInventory(String journeyId, TravelClass travelClass, Quota quota) {
        return inventories.get(key(journeyId, travelClass, quota));
    }

    public List<CoachInventory> findByJourneyAndQuota(String journeyId, Quota quota) {
        List<CoachInventory> result = new ArrayList<CoachInventory>();
        for (CoachInventory inventory : inventories.values()) {
            if (inventory.getJourneyId().equals(journeyId) && inventory.getQuota() == quota) {
                result.add(inventory);
            }
        }
        return result;
    }

    private String key(String journeyId, TravelClass travelClass, Quota quota) {
        return journeyId + ":" + travelClass + ":" + quota;
    }
}
