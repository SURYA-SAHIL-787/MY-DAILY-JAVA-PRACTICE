import java.util.*;

public class StockAllocation {
    private final Map<String, Integer> stock = new LinkedHashMap<>();

    void allocate(int units) {
        if (units <= 0) throw new IllegalArgumentException();

        if (stock.values().stream().mapToLong(Integer::longValue).sum() < units) {
            System.out.println("Insufficient stock");
            return;
        }

        for (Map.Entry<String, Integer> site : stock.entrySet()) {
            int take = Math.min(units, site.getValue());

            if (take == 0) continue;

            site.setValue(site.getValue() - take);

            System.out.println(site.getKey() + " ships " + take);

            units -= take;

            if (units == 0) break;
        }
    }

    public static void main(String[] args) {
        StockAllocation order = new StockAllocation();

        order.stock.put("Pune", 3);
        order.stock.put("Mumbai", 6);

        order.allocate(10);
        order.allocate(7);

        System.out.println(order.stock);
    }
}
