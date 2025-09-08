import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.SortedMap;
import java.util.UUID;

public class Parking {
    public static void main(String[] args) {
        ReservationManager reservationManager = new ReservationManager();
        reservationManager.createReservation();
    }
}

 enum VehicleType {
    BIKE,
    CAR,
    SUV,
    TRUCK,
    MINI_TRUCK,
}

 class ParkingLot {
    private int numberOfFloors; // list
    private String name;
    private int totalCapacity;
    public List<Floor> floorList = new ArrayList<>();

    public ParkingLot(int i, String garage, int cap) {
        this.numberOfFloors = i;
        this.name = garage;
        this.totalCapacity = cap;
    }

    public int getNumberOfFloors() {
        return numberOfFloors;
    }

}

 class Floor {
    private int floorNumber;
    private int capacity;

    private VehicleType type;
    public List<Spot> spotList = new ArrayList<>();
    public ParkingLot parkingLot;

    public Floor(int floorNumber, int capacity, VehicleType type, ParkingLot parkingLot) {
        this.floorNumber = floorNumber;
        this.capacity = capacity;
        this.type = type;
        this.parkingLot = parkingLot;
    }

    public VehicleType getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

}

 class Spot {
    private int spotId;
    public boolean available;

    public Floor floor;

    public Spot(int spotId, boolean available, Floor floor) {
        this.spotId = spotId;
        this.available = available;
        this.floor = floor;
    }

    public int getSpotId() {
        return spotId;
    }


}

 class Reservation {
    public int reservationId;
    public Vehicle vehicle;
    public Spot spot;

    public int startTime;

    public int endTime;

    public Reservation(int id, Vehicle vehicle, Spot spot, int startTime) {
        this.reservationId = id;
        this.vehicle = vehicle;
        this.spot = spot;
        this.startTime = startTime;
    }
}

 class Payment {
    private String paymentId;
    private double amount;
    public Reservation reservation;

    public String status;

    public Payment(String id, Double amount, Reservation reservation, String status) {
        this.paymentId = id;
        this.amount = amount;
        this.reservation = reservation;
        this.status = status;
    }
}

 class Vehicle {
    private String vehicleId;
    private String ownerName;
    public VehicleType vehicleType;

    public Vehicle(String id, String name, VehicleType type) {
        this.vehicleId = id;
        this.ownerName = name;
        this.vehicleType = type;
    }
}

 class Fee {
    public Map<VehicleType, Double> ratePerHour = new HashMap<>();

    public Fee() {
        ratePerHour.put(VehicleType.BIKE, 20.00);
        ratePerHour.put(VehicleType.CAR, 40.00);
        ratePerHour.put(VehicleType.SUV, 50.00);
        ratePerHour.put(VehicleType.MINI_TRUCK, 75.00);
        ratePerHour.put(VehicleType.TRUCK, 100.00);
    }

}

 class ParkingManager {
    // intiate number of floors, and lots
    // assign fees values
    public ParkingLot setupLot() {
        ParkingLot parkingLot = new ParkingLot(5, "garage", 800);
        int x = 1;
        VehicleType[] types = VehicleType.values();
        int number = parkingLot.getNumberOfFloors();
        for (int i = 0; i < number; i++) {
            Floor floor = new Floor(i + 1, 10, types[i % types.length], parkingLot);
            parkingLot.floorList.add(floor);
            for (int j = 0; j < floor.getCapacity(); j++) {
                Spot obj = new Spot(x, true, floor);
                floor.spotList.add(obj);
                x++;
            }
        }
        return parkingLot;
    }

    public Fee setupFee() {
        Fee fee = new Fee();
        return fee;
    }


}

// reservation manager
 class ReservationManager {
    // get empty spots - algorithms
    ParkingManager parkingManager = new ParkingManager();
    ParkingLot parkingLot = parkingManager.setupLot();
    Fee fee = parkingManager.setupFee();

    public Spot getSpots(VehicleType type) {
        for (Floor floor : parkingLot.floorList) {
            if (floor.getType() == type) {
                for (Spot spot : floor.spotList) {
                    if (spot.available) {
                        return spot;
                    }
                }
            }
        }
        return null;
    }

    // create vehicle
    public Vehicle createVehicle(VehicleType type) {
        Random rand = new Random();
        String id = UUID.randomUUID().toString();
        String owner = "Owner" + rand.nextInt();
        Vehicle vehicle = new Vehicle(id, owner, type);
        return vehicle;
    }


    // calculate fees based on time
    public Double calculateFees(Reservation reservation) {
        int seconds = reservation.endTime - reservation.startTime;
        VehicleType type = reservation.vehicle.vehicleType;
        Double price = seconds / 3600.0 * fee.ratePerHour.get(type);
        return price;
    }

    // ask for the payment
    public void createPayment(Reservation reservation, Double amount) {
        Payment payment = new Payment(UUID.randomUUID().toString(), amount, reservation, "paid");
        System.out.println(
                "Payment Done:" + amount + "for Vehicle: " + reservation.vehicle.vehicleType);
    }

    // free the spot
    public void freeSpot(Reservation reservation, boolean mark) {
        reservation.spot.available = !mark;
    }

    public void createReservation() {
        Random rand = new Random();
        VehicleType type = VehicleType.values()[rand.nextInt(VehicleType.values().length)];
        Spot spot = getSpots(type);
        if(spot==null)
        {
            System.out.println("No spot available for the vehicle type:" + type);
        }
        Vehicle vehicle = createVehicle(type);

        Reservation reservation = new Reservation(1, vehicle, spot, 3600);
        freeSpot(reservation, true);
        reservation.endTime = 4800;
        Double fees = calculateFees(reservation);
        createPayment(reservation, fees);
        freeSpot(reservation, false);
    }


}
