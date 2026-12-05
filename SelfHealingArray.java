
import java.util.TreeMap;

public class SelfHealingArray {

    static class MedianWindow {

        TreeMap<Integer, Integer> lower = new TreeMap<>();
        TreeMap<Integer, Integer> upper = new TreeMap<>();

        int lowerSize = 0, upperSize = 0;
        long lowerSum = 0, upperSum = 0;

        void insert(TreeMap<Integer, Integer> map, int x) {
            map.put(x, map.getOrDefault(x, 0) + 1);
        }

        void delete(TreeMap<Integer, Integer> map, int x) {
            if (map.get(x) == 1) {
                map.remove(x);
            } else {
                map.put(x, map.get(x) - 1);
            }
        }

        void add(int x) {

            if (lower.isEmpty() || x <= lower.lastKey()) {
                insert(lower, x);
                lowerSize++;
                lowerSum += x;
            } else {
                insert(upper, x);
                upperSize++;
                upperSum += x;
            }

            balance();
        }

        void remove(int x) {

            if (lower.containsKey(x)) {
                delete(lower, x);
                lowerSize--;
                lowerSum -= x;
            } else {
                delete(upper, x);
                upperSize--;
                upperSum -= x;
            }

            balance();
        }

        void balance() {

            while (lowerSize > upperSize + 1) {

                int x = lower.lastKey();

                delete(lower, x);
                lowerSize--;
                lowerSum -= x;

                insert(upper, x);
                upperSize++;
                upperSum += x;
            }

            while (upperSize > lowerSize) {

                int x = upper.firstKey();

                delete(upper, x);
                upperSize--;
                upperSum -= x;

                insert(lower, x);
                lowerSize++;
                lowerSum += x;
            }
        }

        long cost() {

            if (lower.isEmpty()) {
                return 0;
            }

            long median = lower.lastKey();

            return median * lowerSize - lowerSum
                    + upperSum - median * upperSize;
        }
    }

    public static int longestHealedArray(
            int[] nums, long budget) {

        MedianWindow window = new MedianWindow();

        int left = 0;
        int maxLength = 0;

        for (int right = 0; right < nums.length; right++) {

            window.add(nums[right]);

            while (window.cost() > budget) {
                window.remove(nums[left]);
                left++;
            }

            maxLength = Math.max(
                    maxLength, right - left + 1);
        }

        return maxLength;
    }

    public static void main(String[] args) {

        int[] nums = {2, 4, 3, 8, 9};
        long budget = 3;

        System.out.println(longestHealedArray(nums, budget));
    }
}
