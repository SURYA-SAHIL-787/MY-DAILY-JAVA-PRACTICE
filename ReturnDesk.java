import java.util.*;

public class ReturnDesk {

    interface Policy {
        boolean accepts(int days, boolean opened);
    }

    private final Map<String, Policy> rules = new HashMap<>();

    ReturnDesk() {
        rules.put("Shoes", (days, opened) -> days <= 14);

        rules.put("Cosmetics",
                (days, opened) -> days <= 7 && !opened);
    }

    void check(String category, int days, boolean opened) {
        Policy rule = rules.get(category);

        if (days < 0 || rule == null) {
            System.out.println("Manual review");
            return;
        }

        System.out.println(category + (rule.accepts(days, opened)
            ? " accepted" : " rejected"));
    }

    public static void main(String[] args) {
        ReturnDesk desk = new ReturnDesk();

        desk.check("Shoes", 10, true);
        desk.check("Cosmetics", 2, true);
        desk.check("Cosmetics", 7, false);
    }
}
