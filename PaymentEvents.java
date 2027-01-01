import java.util.*;

public class PaymentEvents {
    private final Set<String> processed = new HashSet<>();
    private final Map<String, Long> paid = new HashMap<>();

    void capture(String paymentId, String orderId, long rupees) {
        if (rupees <= 0) throw new IllegalArgumentException();

        if (!processed.add(paymentId)) {
            System.out.println("Ignored duplicate " + paymentId);
            return;
        }

        paid.merge(orderId, rupees, Long::sum);
    }

    public static void main(String[] args) {
        PaymentEvents gateway = new PaymentEvents();

        gateway.capture("P1", "ORD9", 700);
        gateway.capture("P1", "ORD9", 700);
        gateway.capture("P2", "ORD9", 300);

        System.out.println(gateway.paid);
    }
}
