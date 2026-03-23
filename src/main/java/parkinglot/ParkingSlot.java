package parkinglot;

import java.util.Objects;

public final class ParkingSlot {
    private final String slotNumber;
    private final SlotType slotType;
    private final int floor;
    private final int position;
    private boolean occupied;

    public ParkingSlot(String slotNumber, SlotType slotType, int floor, int position) {
        this.slotNumber = Objects.requireNonNull(slotNumber, "slotNumber must not be null");
        this.slotType = Objects.requireNonNull(slotType, "slotType must not be null");
        this.floor = floor;
        this.position = position;
        this.occupied = false;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public SlotType getSlotType() {
        return slotType;
    }

    public int getFloor() {
        return floor;
    }

    public int getPosition() {
        return position;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public int distanceFromGate(EntryGate gate) {
        return Math.abs(floor - gate.getFloor()) * 100 + Math.abs(position - gate.getPosition());
    }
}
