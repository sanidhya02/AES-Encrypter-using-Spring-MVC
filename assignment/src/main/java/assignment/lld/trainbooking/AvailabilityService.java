package assignment.lld.trainbooking;

import java.util.EnumMap;
import java.util.Map;

public class AvailabilityService {
    private final InventoryRepository inventoryRepository;

    public AvailabilityService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public Map<TravelClass, Integer> checkAvailability(String journeyId, Quota quota) {
        Map<TravelClass, Integer> availability = new EnumMap<TravelClass, Integer>(TravelClass.class);
        for (CoachInventory inventory : inventoryRepository.findByJourneyAndQuota(journeyId, quota)) {
            availability.put(inventory.getTravelClass(), inventory.availableSeats());
        }
        return availability;
    }
}
