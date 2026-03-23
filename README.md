# Multilevel Parking Lot Design (Java)

## Class Diagram

![Parking Lot Class Diagram](docs/class-diagram.png)

This class diagram shows the complete architecture of the multilevel parking lot system with all entities and their relationships.

## Design And Approach

The design models a parking lot with floors, gates, and slots and follows all required business rules.

1. Slot and vehicle compatibility
- `TWO_WHEELER` -> `SMALL`, `MEDIUM`, `LARGE`
- `CAR` -> `MEDIUM`, `LARGE`
- `BUS` -> `LARGE`

2. Allocation strategy
- The request includes `requestedSlotType`.
- The system treats that type as the minimum acceptable type and can upgrade to larger compatible slots.
- From all available compatible slots, the nearest slot is chosen based on gate distance:
`abs(floorDiff) * 100 + abs(positionDiff)`.
- Tie-breaking is deterministic: by slot type rank, then slot number.

3. Ticketing
- On `park(...)`, system allocates a slot, marks it occupied, and creates a `ParkingTicket` containing:
vehicle details, allocated slot number, allocated slot type, entry time, and entry gate id.

4. Billing
- On `exit(...)`, parking duration is computed as ceiling hours with minimum 1 hour.
- Bill amount = `parkedHours * hourlyRate(allocatedSlotType)`.
- Billing is based on allocated slot type, not vehicle type.

5. Multi-entry gate support
- Parking lot stores multiple entry gates.
- Nearest slot is computed with respect to the given `entryGateID`.

## APIs Supported

1. `park(vehicleDetails, entryTime, requestedSlotType, entryGateID)`
- Returns `ParkingTicket`.

2. `status()`
- Returns availability by slot type as `Map<SlotType, SlotAvailability>`.

3. `exit(parkingTicket, exitTime)` and `exit(parkingTicketId, exitTime)`
- Returns `Bill` with computed amount.

## Project Structure

- `src/main/java/parkinglot/`: main Java implementation

## Compile And Run

Compile:

```bash
javac -d out src/main/java/parkinglot/*.java
```

Run sample:

```bash
java -cp out parkinglot.Main
```
