package parkinglot;

import java.time.LocalDateTime;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        ParkingLot parkingLot = SampleDataFactory.buildSampleParkingLot();

        VehicleDetails bike = new VehicleDetails("KA01AB1234", VehicleType.TWO_WHEELER);
        ParkingTicket ticket = parkingLot.park(
                bike,
                LocalDateTime.of(2026, 3, 23, 10, 0, 0),
                SlotType.SMALL,
                "G1");

        System.out.println("Ticket ID: " + ticket.getTicketId());
        System.out.println(
                "Allocated Slot: " + ticket.getAllocatedSlotNumber() + " (" + ticket.getAllocatedSlotType() + ")");
        System.out.println("Status: " + parkingLot.status());

        Bill bill = parkingLot.exit(ticket, LocalDateTime.of(2026, 3, 23, 12, 10, 0));
        System.out.println("Bill Amount: " + bill.getTotalAmount());
        System.out.println("Status After Exit: " + parkingLot.status());
    }
}
