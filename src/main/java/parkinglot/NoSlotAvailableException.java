package parkinglot;

public class NoSlotAvailableException extends ParkingLotException {
    public NoSlotAvailableException(String message) {
        super(message);
    }
}
