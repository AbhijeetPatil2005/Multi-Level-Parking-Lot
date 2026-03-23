package parkinglot;

public class InvalidRequestException extends ParkingLotException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
