package parkinglot;

import java.util.List;
import java.util.Map;

public final class SampleDataFactory {
    private SampleDataFactory() {
    }

    public static ParkingLot buildSampleParkingLot() {
        List<EntryGate> gates = List.of(
                new EntryGate("G1", 0, 0),
                new EntryGate("G2", 1, 20));

        List<ParkingSlot> slots = List.of(
                new ParkingSlot("S-001", SlotType.SMALL, 0, 2),
                new ParkingSlot("S-002", SlotType.SMALL, 1, 18),
                new ParkingSlot("M-001", SlotType.MEDIUM, 0, 8),
                new ParkingSlot("M-002", SlotType.MEDIUM, 1, 24),
                new ParkingSlot("L-001", SlotType.LARGE, 0, 15),
                new ParkingSlot("L-002", SlotType.LARGE, 2, 3));

        Map<SlotType, Double> hourlyRates = Map.of(
                SlotType.SMALL, 20.0,
                SlotType.MEDIUM, 40.0,
                SlotType.LARGE, 80.0);

        return new ParkingLot(slots, gates, hourlyRates);
    }
}
