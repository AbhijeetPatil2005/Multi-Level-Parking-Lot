package parkinglot;

import java.util.Objects;

public final class VehicleDetails {
    private final String registrationNumber;
    private final VehicleType vehicleType;
    private final String color;

    public VehicleDetails(String registrationNumber, VehicleType vehicleType, String color) {
        this.registrationNumber = Objects.requireNonNull(registrationNumber, "registrationNumber must not be null");
        this.vehicleType = Objects.requireNonNull(vehicleType, "vehicleType must not be null");
        this.color = color == null ? "" : color;
    }

    public VehicleDetails(String registrationNumber, VehicleType vehicleType) {
        this(registrationNumber, vehicleType, "");
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public String getColor() {
        return color;
    }
}
