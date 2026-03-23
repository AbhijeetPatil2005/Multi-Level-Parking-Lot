package parkinglot;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class ParkingLot {
    private static final List<SlotType> SLOT_ORDER = List.of(SlotType.SMALL, SlotType.MEDIUM, SlotType.LARGE);

    private static final Map<VehicleType, List<SlotType>> VEHICLE_COMPATIBILITY = Map.of(
            VehicleType.TWO_WHEELER, List.of(SlotType.SMALL, SlotType.MEDIUM, SlotType.LARGE),
            VehicleType.CAR, List.of(SlotType.MEDIUM, SlotType.LARGE),
            VehicleType.BUS, List.of(SlotType.LARGE));

    private final Map<String, ParkingSlot> slotsByNumber;
    private final Map<String, EntryGate> gatesById;
    private final Map<SlotType, Double> hourlyRates;
    private final Map<String, ParkingTicket> activeTickets = new HashMap<>();

    public ParkingLot(List<ParkingSlot> slots, List<EntryGate> gates, Map<SlotType, Double> hourlyRates) {
        if (slots == null || slots.isEmpty()) {
            throw new InvalidRequestException("Parking lot must have at least one slot");
        }
        if (gates == null || gates.isEmpty()) {
            throw new InvalidRequestException("Parking lot must have at least one gate");
        }
        Objects.requireNonNull(hourlyRates, "hourlyRates must not be null");

        this.slotsByNumber = new HashMap<>();
        for (ParkingSlot slot : slots) {
            if (this.slotsByNumber.put(slot.getSlotNumber(), slot) != null) {
                throw new InvalidRequestException("Duplicate slot number: " + slot.getSlotNumber());
            }
        }

        this.gatesById = new HashMap<>();
        for (EntryGate gate : gates) {
            if (this.gatesById.put(gate.getGateId(), gate) != null) {
                throw new InvalidRequestException("Duplicate gate id: " + gate.getGateId());
            }
        }

        this.hourlyRates = new EnumMap<>(SlotType.class);
        for (SlotType slotType : SlotType.values()) {
            Double rate = hourlyRates.get(slotType);
            if (rate == null) {
                throw new InvalidRequestException("Missing hourly rate for slot type: " + slotType);
            }
            this.hourlyRates.put(slotType, rate);
        }
    }

    public ParkingTicket park(
            VehicleDetails vehicleDetails,
            LocalDateTime entryTime,
            SlotType requestedSlotType,
            String entryGateID) {

        Objects.requireNonNull(vehicleDetails, "vehicleDetails must not be null");
        Objects.requireNonNull(entryTime, "entryTime must not be null");
        Objects.requireNonNull(requestedSlotType, "requestedSlotType must not be null");

        EntryGate gate = gatesById.get(entryGateID);
        if (gate == null) {
            throw new InvalidRequestException("Unknown gate id: " + entryGateID);
        }

        List<SlotType> candidateSlotTypes = candidateSlotTypes(vehicleDetails.getVehicleType(), requestedSlotType);
        ParkingSlot allocatedSlot = findNearestAvailableSlot(gate, candidateSlotTypes);
        if (allocatedSlot == null) {
            throw new NoSlotAvailableException("No compatible slot available");
        }

        allocatedSlot.setOccupied(true);

        ParkingTicket ticket = new ParkingTicket(
                "T-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10),
                vehicleDetails,
                allocatedSlot.getSlotNumber(),
                allocatedSlot.getSlotType(),
                entryTime,
                entryGateID);
        activeTickets.put(ticket.getTicketId(), ticket);
        return ticket;
    }

    public Map<SlotType, SlotAvailability> status() {
        Map<SlotType, SlotAvailability> status = new EnumMap<>(SlotType.class);
        for (SlotType slotType : SlotType.values()) {
            status.put(slotType, new SlotAvailability(0, 0, 0));
        }

        for (ParkingSlot slot : slotsByNumber.values()) {
            SlotAvailability existing = status.get(slot.getSlotType());
            int total = existing.total() + 1;
            int occupied = existing.occupied() + (slot.isOccupied() ? 1 : 0);
            int available = existing.available() + (slot.isOccupied() ? 0 : 1);
            status.put(slot.getSlotType(), new SlotAvailability(total, available, occupied));
        }

        return status;
    }

    public Bill exit(ParkingTicket parkingTicket, LocalDateTime exitTime) {
        Objects.requireNonNull(parkingTicket, "parkingTicket must not be null");
        return exit(parkingTicket.getTicketId(), exitTime);
    }

    public Bill exit(String parkingTicketId, LocalDateTime exitTime) {
        Objects.requireNonNull(parkingTicketId, "parkingTicketId must not be null");
        Objects.requireNonNull(exitTime, "exitTime must not be null");

        ParkingTicket ticket = activeTickets.remove(parkingTicketId);
        if (ticket == null) {
            throw new TicketNotFoundException("Ticket not found or already closed: " + parkingTicketId);
        }

        if (exitTime.isBefore(ticket.getEntryTime())) {
            activeTickets.put(ticket.getTicketId(), ticket);
            throw new InvalidRequestException("Exit time cannot be before entry time");
        }

        long durationSeconds = Duration.between(ticket.getEntryTime(), exitTime).getSeconds();
        long parkedHours = Math.max(1, (long) Math.ceil(durationSeconds / 3600.0));

        ParkingSlot slot = slotsByNumber.get(ticket.getAllocatedSlotNumber());
        slot.setOccupied(false);

        double hourlyRate = hourlyRates.get(ticket.getAllocatedSlotType());
        double totalAmount = parkedHours * hourlyRate;

        return new Bill(
                ticket.getTicketId(),
                ticket.getAllocatedSlotNumber(),
                ticket.getAllocatedSlotType(),
                ticket.getEntryTime(),
                exitTime,
                parkedHours,
                hourlyRate,
                totalAmount);
    }

    private List<SlotType> candidateSlotTypes(VehicleType vehicleType, SlotType requestedSlotType) {
        List<SlotType> allowed = VEHICLE_COMPATIBILITY.get(vehicleType);
        if (allowed == null || !allowed.contains(requestedSlotType)) {
            throw new InvalidRequestException(vehicleType + " cannot request " + requestedSlotType + " slot");
        }

        int start = allowed.indexOf(requestedSlotType);
        return new ArrayList<>(allowed.subList(start, allowed.size()));
    }

    private ParkingSlot findNearestAvailableSlot(EntryGate gate, List<SlotType> candidateSlotTypes) {
        Map<SlotType, Integer> rankByType = new EnumMap<>(SlotType.class);
        for (int i = 0; i < SLOT_ORDER.size(); i++) {
            rankByType.put(SLOT_ORDER.get(i), i);
        }

        return slotsByNumber.values().stream()
                .filter(slot -> !slot.isOccupied())
                .filter(slot -> candidateSlotTypes.contains(slot.getSlotType()))
                .min(Comparator
                        .comparingInt((ParkingSlot slot) -> slot.distanceFromGate(gate))
                        .thenComparingInt(slot -> rankByType.get(slot.getSlotType()))
                        .thenComparing(ParkingSlot::getSlotNumber))
                .orElse(null);
    }

    public record SlotAvailability(int total, int available, int occupied) {
    }
}
