import java.util.*;

class CityGraph {
    private final Map<String, Map<String, Integer>> adj = new HashMap<>();

    public void addRoad(String from, String to, int travelTimeMins) {
        adj.computeIfAbsent(from, k -> new HashMap<>()).put(to, travelTimeMins);
        adj.putIfAbsent(to, new HashMap<>());
    }

    public int getShortestTime(String start, String end) {
        if (start.equals(end)) return 0;
        Map<String, Integer> dist = new HashMap<>();
        PriorityQueue> pq = new PriorityQueue<>(Map.Entry.comparingByValue());

        for (String node : adj.keySet()) dist.put(node, Integer.MAX_VALUE);
        dist.put(start, 0);
        pq.offer(new AbstractMap.SimpleEntry<>(start, 0));

        while (!pq.isEmpty()) {
            Map.Entry<String, Integer> curr = pq.poll();
            String u = curr.getKey();
            int d = curr.getValue();

            if (u.equals(end)) return d;
            if (d > dist.getOrDefault(u, Integer.MAX_VALUE)) continue;

            for (Map.Entry<String, Integer> edge : adj.getOrDefault(u, Collections.emptyMap()).entrySet()) {
                String v = edge.getKey();
                int newDist = d + edge.getValue();
                if (newDist < dist.getOrDefault(v, Integer.MAX_VALUE)) {
                    dist.put(v, newDist);
                    pq.offer(new AbstractMap.SimpleEntry<>(v, newDist));
                }
            }
        }
        return Integer.MAX_VALUE;
    }
}

class RideRequest {
    final String riderName;
    final String pickup;
    final String dropoff;
    final double maxDetourMultiplier;
    final int passengers;

    private RideRequest(Builder builder) {
        this.riderName = builder.riderName;
        this.pickup = builder.pickup;
        this.dropoff = builder.dropoff;
        this.maxDetourMultiplier = builder.maxDetourMultiplier;
        this.passengers = builder.passengers;
    }

    public static class Builder {
        private final String riderName;
        private final String pickup;
        private final String dropoff;
        private double maxDetourMultiplier = 1.5;
        private int passengers = 1;

        public Builder(String riderName, String pickup, String dropoff) {
            this.riderName = riderName;
            this.pickup = pickup;
            this.dropoff = dropoff;
        }

        public Builder maxDetourMultiplier(double val) { this.maxDetourMultiplier = val; return this; }
        public Builder passengers(int val) { this.passengers = val; return this; }
        public RideRequest build() { return new RideRequest(this); }
    }
}

interface RideContract {
    double calculateFare(RideRequest req, int actualTime, int soloTime);
}

class SoloRide implements RideContract {
    @Override
    public double calculateFare(RideRequest req, int actualTime, int soloTime) {
        return soloTime * 12.0;
    }
}

class PoolRide implements RideContract {
    private final int maxCapacity;
    private final List<RideRequest> activePassengers = new ArrayList<>();
    private final List<String> routeWaypoints = new ArrayList<>();

    public PoolRide(int maxCapacity, RideRequest initialRequest) {
        this.maxCapacity = maxCapacity;
        this.activePassengers.add(initialRequest);
        this.routeWaypoints.add(initialRequest.pickup);
        this.routeWaypoints.add(initialRequest.dropoff);
    }

    public boolean canAcceptPoolRequest(CityGraph graph, RideRequest newReq) {
        int currentLoad = activePassengers.stream().mapToInt(r -> r.passengers).sum();
        if (currentLoad + newReq.passengers > maxCapacity) return false;

        List<RideRequest> candidateRiders = new ArrayList<>(activePassengers);
        candidateRiders.add(newReq);

        // Try all valid insertion positions for newReq.pickup (i) and newReq.dropoff (j > i)
        for (int i = 0; i <= routeWaypoints.size(); i++) {
            for (int j = i + 1; j <= routeWaypoints.size() + 1; j++) {
                List<String> candidateRoute = new ArrayList<>(routeWaypoints);
                candidateRoute.add(i, newReq.pickup);
                candidateRoute.add(j, newReq.dropoff);

                if (isRouteValid(graph, candidateRoute, candidateRiders)) {
                    routeWaypoints.clear();
                    routeWaypoints.addAll(candidateRoute);
                    activePassengers.add(newReq);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isRouteValid(CityGraph graph, List<String> route, List<RideRequest> riders) {
        // Precompute cumulative arrival time at each waypoint index
        int[] arrivalTimes = new int[route.size()];
        for (int k = 1; k < route.size(); k++) {
            int leg = graph.getShortestTime(route.get(k - 1), route.get(k));
            if (leg == Integer.MAX_VALUE) return false;
            arrivalTimes[k] = arrivalTimes[k - 1] + leg;
        }

        for (RideRequest r : riders) {
            int pickIdx = route.indexOf(r.pickup);
            int dropIdx = route.lastIndexOf(r.dropoff);
            if (pickIdx == -1 || dropIdx <= pickIdx) return false;

            int actualTripTime = arrivalTimes[dropIdx] - arrivalTimes[pickIdx];
            int soloTime = graph.getShortestTime(r.pickup, r.dropoff);
            if (actualTripTime > soloTime * r.maxDetourMultiplier) {
                return false;
            }
        }
        return true;
    }

    @Override
    public double calculateFare(RideRequest req, int actualTime, int soloTime) {
        double detourRatio = (double) actualTime / soloTime;
        double discount = detourRatio > 1.2 ? 0.30 : 0.20; // Higher discount if rider endured more detour
        return (soloTime * 12.0) * (1.0 - discount);
    }

    public List<String> getRouteWaypoints() { return Collections.unmodifiableList(routeWaypoints); }
}

public class CarpoolDispatchSystem {
    public static void main(String[] args) {
        CityGraph city = new CityGraph();
        city.addRoad("A", "B", 5);
        city.addRoad("B", "C", 10);
        city.addRoad("A", "C", 20);
        city.addRoad("C", "D", 8);
        city.addRoad("B", "D", 15);

        RideRequest r1 = new RideRequest.Builder("Ananya", "A", "D").build();
        RideRequest r2 = new RideRequest.Builder("Rohan", "B", "C").build();

        PoolRide pool = new PoolRide(4, r1);
        boolean accepted = pool.canAcceptPoolRequest(city, r2);

        System.out.println("Pool Request Accepted: " + accepted);
        System.out.println("Optimized Waypoints: " + pool.getRouteWaypoints());
        System.out.printf("Ananya Pool Fare: Rs. %.2f%n", pool.calculateFare(r1, 23, 20));
        System.out.printf("Rohan Pool Fare: Rs. %.2f%n", pool.calculateFare(r2, 10, 10));
    }
}
