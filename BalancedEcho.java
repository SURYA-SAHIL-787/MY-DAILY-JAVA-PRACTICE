import java.util.*;

public class BalancedEcho {

    /*
     * Question: Balanced Echo
     *
     * Given an integer array, count the number of contiguous
     * subarrays that satisfy both conditions:
     *
     * 1. The first and last elements are equal.
     * 2. The number of even and odd elements is equal.
     *
     * Example:
     * Input:  [2, 1, 3, 2, 1, 3]
     * Output: 3
     *
     * Valid subarrays:
     * [2, 1, 3, 2]
     * [1, 3, 2, 1]
     * [3, 2, 1, 3]
     *
     * Constraints:
     * 1 <= arr.length <= 100000
     * -10^9 <= arr[i] <= 10^9
     */

    public static long countBalancedEcho(int[] arr) {
        Map<Integer, Map<Integer, Integer>> map = new HashMap<>();

        int balance = 0;
        long count = 0;

        for (int num : arr) {
            map.putIfAbsent(num, new HashMap<>());

            Map<Integer, Integer> freq = map.get(num);

            freq.put(balance, freq.getOrDefault(balance, 0) + 1);

            balance += (num % 2 == 0) ? 1 : -1;

            count += freq.getOrDefault(balance, 0);
        }

        return count;
    }

    public static void main(String[] args) {
        int[] arr = {2, 1, 3, 2, 1, 3};

        System.out.println(countBalancedEcho(arr));
    }
}
