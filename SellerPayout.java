import java.util.*;

public class SellerPayout {

    abstract static class Entry {
        final String seller;
        final long amount;

        Entry(String seller, long amount) {
            if (amount <= 0) throw new IllegalArgumentException();

            this.seller = seller;
            this.amount = amount;
        }

        abstract long change();
    }

    static class Sale extends Entry {

        Sale(String seller, long amount) {
            super(seller, amount);
        }

        long change() {
            return amount;
        }
    }

    static class Refund extends Entry {

        Refund(String seller, long amount) {
            super(seller, amount);
        }

        long change() {
            return -amount;
        }
    }

    public static void main(String[] args) {

        List<Entry> ledger = Arrays.asList(
            new Sale("Zen", 1200),
            new Sale("Ace", 900),
            new Refund("Zen", 200),
            new Sale("Ace", 500)
        );

        Map<String, Long> totals = new TreeMap<>();

        for (Entry e : ledger) {
            totals.merge(e.seller, e.change(), Long::sum);
        }

        totals.forEach((seller, net) ->
            System.out.println(seller + " Rs. " + net));
    }
}
