import java.util.*;
import java.time.LocalTime;

public class ParcelTracker {
    private final NavigableMap<LocalTime, String> scans = new TreeMap<>();

    void scan(String time, String status) {
        scans.put(LocalTime.parse(time), status);
    }

    String statusAt(String time) {
        Map.Entry<LocalTime, String> scan =
            scans.floorEntry(LocalTime.parse(time));

        return scan == null ? "No scan yet" : scan.getValue();
    }

    public static void main(String[] args) {
        ParcelTracker parcel = new ParcelTracker();

        parcel.scan("09:00", "Packed");
        parcel.scan("16:30", "Delivered");
        parcel.scan("11:20", "Out for delivery");

        System.out.println(parcel.statusAt("13:00"));
        System.out.println(parcel.statusAt("16:30"));
    }
}
