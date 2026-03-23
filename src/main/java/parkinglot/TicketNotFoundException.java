package parkinglot;

public class TicketNotFoundException extends ParkingLotException {
    public TicketNotFoundException(String message) {
        super(message);
    }
}
