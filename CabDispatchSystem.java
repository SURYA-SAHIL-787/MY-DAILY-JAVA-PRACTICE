import java.util.*;

enum VehicleType {
    MINI(10.0), SEDAN(15.0), SUV(22.0);
    private final double ratePerKm;
    VehicleType(double ratePerKm) { this.ratePerKm = ratePerKm; }
    public double getRatePerKm() { return ratePerKm; }
}

enum DriverStatus {
    AVAILABLE, ON_TRIP, OFFLINE
}

class Location {
    private final double x;
    private final double y;

    public Location(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double distanceTo(Location other) {
        return Math.hypot(this.x - other.x, this.y - other.y);
    }
}

class Rider {
    private final String id;
    private final String name;

    public Rider(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getName() { return name; }
}

class Driver {
    private final String id;
    private final String name;
    private final VehicleType vehicleType;
    private Location location;
    private DriverStatus status;

    public Driver(String id, String name, VehicleType vehicleType, Location location) {
        this.id = id;
        this.name = name;
        this.vehicleType = vehicleType;
        this.location = location;
        this.status = DriverStatus.AVAILABLE;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public VehicleType getVehicleType() { return vehicleType; }
    public Location getLocation() { return location; }
    public DriverStatus getStatus() { return status; }

    public void setLocation(Location location) { this.location = location; }
    public void setStatus(DriverStatus status) { this.status = status; }
}

class Ride {
    private final String rideId;
    private final Rider rider;
    private final Driver driver;
    private final double fare;

    public Ride(String rideId, Rider rider, Driver driver, double fare) {
        this.rideId = rideId;
        this.rider = rider;
        this.driver = driver;
        this.fare = fare;
    }

    @Override
    public String toString() {
        return String.format("Ride[%s] | Rider: %s | Driver: %s (%s) | Fare: Rs. %.2f",
                rideId, rider.getName(), driver.getName(), driver.getVehicleType(), fare);
    }
}

interface PricingStrategy {
    double calculateFare(double distance, VehicleType type, int activeRequests, int availableDrivers);
}

class StandardPricing implements PricingStrategy {
    @Override
    public double calculateFare(double distance, VehicleType type, int activeRequests, int availableDrivers) {
        return Math.max(50.0, distance * type.getRatePerKm());
    }
}

class SurgePricing implements PricingStrategy {
    @Override
    public double calculateFare(double distance, VehicleType type, int activeRequests, int availableDrivers) {
        double base = Math.max(50.0, distance * type.getRatePerKm());
        double multiplier = (availableDrivers == 0 || activeRequests > availableDrivers)
                ? 1.0 + (0.25 * (activeRequests - availableDrivers))
                : 1.0;
        return base * Math.min(multiplier, 3.0);
    }
}

class DispatchSystem {
    // Segregating drivers by VehicleType avoids scanning irrelevant vehicle tiers
    private final Map<VehicleType, List<Driver>> driversByType = new EnumMap<>(VehicleType.class);
    private PricingStrategy pricingStrategy;
    private int activeRequests = 0;

    public DispatchSystem(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
        for (VehicleType type : VehicleType.values()) {
            driversByType.put(type, new ArrayList<>());
        }
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }

    public void registerDriver(Driver driver) {
        driversByType.get(driver.getVehicleType()).add(driver);
    }

    public Ride requestRide(Rider rider, Location pickup, Location dropoff, VehicleType type) {
        activeRequests++;
        List<Driver> candidates = driversByType.get(type);

        // Min-Heap ordered by distance from pickup location
        PriorityQueue<Driver> nearestHeap = new PriorityQueue<>(
                Comparator.comparingDouble(d -> d.getLocation().distanceTo(pickup))
        );

        int availableCount = 0;
        for (Driver d : candidates) {
            if (d.getStatus() == DriverStatus.AVAILABLE) {
                nearestHeap.offer(d);
                availableCount++;
            }
        }

        if (nearestHeap.isEmpty()) {
            activeRequests--;
            throw new IllegalStateException("No available drivers for " + type);
        }

        Driver assigned = nearestHeap.poll();
        assigned.setStatus(DriverStatus.ON_TRIP);

        double tripDistance = pickup.distanceTo(dropoff);
        double fare = pricingStrategy.calculateFare(tripDistance, type, activeRequests, availableCount);
        activeRequests--;

        return new Ride(UUID.randomUUID().toString().substring(0, 6).toUpperCase(), rider, assigned, fare);
    }
}

public class CabDispatchSystem {
    public static void main(String[] args) {
        DispatchSystem system = new DispatchSystem(new StandardPricing());
        system.registerDriver(new Driver("D1", "Arjun", VehicleType.SEDAN, new Location(2, 3)));
        system.registerDriver(new Driver("D2", "Meera", VehicleType.SEDAN, new Location(10, 12)));
        system.registerDriver(new Driver("D3", "Vikram", VehicleType.SUV, new Location(1, 1)));

        Rider riderA = new Rider("R1", "Karthik");
        Ride ride1 = system.requestRide(riderA, new Location(3, 4), new Location(8, 10), VehicleType.SEDAN);
        System.out.println(ride1);
    }
}
