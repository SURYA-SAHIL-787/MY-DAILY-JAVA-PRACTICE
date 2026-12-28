import java.util.*;

public class FreePeak {

    /*
     * Question: Free Peak
     *
     * Given an array of positive integers and a budget K,
     * find the length of the longest contiguous subarray
     * whose sum does not exceed K after making exactly
     * one occurrence of its largest element free.
     *
     * The free element still contributes to the length.
     *
     * Example:
     * Input:  arr = [4, 2, 8, 1, 3], K = 6
     * Output: 4
     *
     * Explanation:
     * Choose the subarray [2, 8, 1, 3].
     * Make 8 free.
     * Remaining sum = 2 + 1 + 3 = 6.
     * Therefore, the maximum length is 4.
     *
     * Constraints:
     * 1 <= arr.length <= 100000
     * 1 <= arr[i] <= 10^9
     * 0 <= K <= 10^14
     */

    public static int longestFreePeak(int[] arr, long k) {
        Deque<Integer> deque = new ArrayDeque<>();

        int left = 0;
        int maxLength = 0;
        long sum = 0;

        for (int right = 0; right < arr.length; right++) {
            sum += arr[right];

            while (!deque.isEmpty()
                    && arr[deque.peekLast()] <= arr[right]) {
                deque.pollLast();
            }

            deque.offerLast(right);

            while (sum - arr[deque.peekFirst()] > k) {
                if (deque.peekFirst() == left) {
                    deque.pollFirst();
                }

                sum -= arr[left];
                left++;
            }

            maxLength = Math.max(maxLength, right - left + 1);
        }

        return maxLength;
    }

    public static void main(String[] args) {
        int[] arr = {4, 2, 8, 1, 3};
        long k = 6;

        System.out.println(longestFreePeak(arr, k));
    }
}
