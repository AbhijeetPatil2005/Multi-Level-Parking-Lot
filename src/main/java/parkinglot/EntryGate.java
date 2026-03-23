package parkinglot;

import java.util.Objects;

public final class EntryGate {
    private final String gateId;
    private final int floor;
    private final int position;

    public EntryGate(String gateId, int floor, int position) {
        this.gateId = Objects.requireNonNull(gateId, "gateId must not be null");
        this.floor = floor;
        this.position = position;
    }

    public String getGateId() {
        return gateId;
    }

    public int getFloor() {
        return floor;
    }

    public int getPosition() {
        return position;
    }
}
