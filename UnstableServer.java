
import java.util.HashMap;

public class UnstableServer {

    public static int detectInstability(int[] loads, int k) {

        HashMap<Integer, Integer> map = new HashMap<>();

        for (int i = 0; i < loads.length; i++) {

            if (i >= k) {
                int old = loads[i - k];
                map.put(old, map.get(old) - 1);

                if (map.get(old) == 0) {
                    map.remove(old);
                }
            }

            map.put(loads[i],
                    map.getOrDefault(loads[i], 0) + 1);

            if (map.get(loads[i]) >= 3) {
                return i;
            }
        }

        return -1;
    }

    public static void main(String[] args) {

        int[] loads = {4, 7, 4, 2, 4, 7, 7};
        int k = 5;

        System.out.println(detectInstability(loads, k));
    }
}
