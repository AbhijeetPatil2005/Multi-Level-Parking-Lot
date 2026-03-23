package parkinglot;

import java.time.LocalDateTime;
import java.util.Objects;

public final class Bill {
    private final String ticketId;
    private final String slotNumber;
    private final SlotType slotType;
    private final LocalDateTime entryTime;
    private final LocalDateTime exitTime;
    private final long parkedHours;
    private final double hourlyRate;
    private final double totalAmount;

    public Bill(
            String ticketId,
            String slotNumber,
            SlotType slotType,
            LocalDateTime entryTime,
            LocalDateTime exitTime,
            long parkedHours,
            double hourlyRate,
            double totalAmount) {
        this.ticketId = Objects.requireNonNull(ticketId, "ticketId must not be null");
        this.slotNumber = Objects.requireNonNull(slotNumber, "slotNumber must not be null");
        this.slotType = Objects.requireNonNull(slotType, "slotType must not be null");
        this.entryTime = Objects.requireNonNull(entryTime, "entryTime must not be null");
        this.exitTime = Objects.requireNonNull(exitTime, "exitTime must not be null");
        this.parkedHours = parkedHours;
        this.hourlyRate = hourlyRate;
        this.totalAmount = totalAmount;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public SlotType getSlotType() {
        return slotType;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public long getParkedHours() {
        return parkedHours;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}
