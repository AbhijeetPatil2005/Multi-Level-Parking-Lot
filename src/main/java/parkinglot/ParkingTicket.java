package parkinglot;

import java.time.LocalDateTime;
import java.util.Objects;

public final class ParkingTicket {
    private final String ticketId;
    private final VehicleDetails vehicleDetails;
    private final String allocatedSlotNumber;
    private final SlotType allocatedSlotType;
    private final LocalDateTime entryTime;
    private final String entryGateId;

    public ParkingTicket(
            String ticketId,
            VehicleDetails vehicleDetails,
            String allocatedSlotNumber,
            SlotType allocatedSlotType,
            LocalDateTime entryTime,
            String entryGateId) {
        this.ticketId = Objects.requireNonNull(ticketId, "ticketId must not be null");
        this.vehicleDetails = Objects.requireNonNull(vehicleDetails, "vehicleDetails must not be null");
        this.allocatedSlotNumber = Objects.requireNonNull(allocatedSlotNumber, "allocatedSlotNumber must not be null");
        this.allocatedSlotType = Objects.requireNonNull(allocatedSlotType, "allocatedSlotType must not be null");
        this.entryTime = Objects.requireNonNull(entryTime, "entryTime must not be null");
        this.entryGateId = Objects.requireNonNull(entryGateId, "entryGateId must not be null");
    }

    public String getTicketId() {
        return ticketId;
    }

    public VehicleDetails getVehicleDetails() {
        return vehicleDetails;
    }

    public String getAllocatedSlotNumber() {
        return allocatedSlotNumber;
    }

    public SlotType getAllocatedSlotType() {
        return allocatedSlotType;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public String getEntryGateId() {
        return entryGateId;
    }
}
