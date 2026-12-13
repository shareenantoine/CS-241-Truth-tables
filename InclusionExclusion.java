import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class InclusionExclusion {

    // Print required banner on line 1 using name, student ID 24770719, keyword, and live clock
    static void printBanner(String keyword) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("CS241 | Shareen Antoine | 24770719 | " + keyword + " | " + now);
    }

    // Euclidean gcd helper reused from Problem 2
    static long gcd(long a, long b) {
        long x = a;
        long y = b;
        while (y != 0) {
            long rem = x % y;
            x = y;
            y = rem;
        }
        return x;
    }

    // Divide before multiplying to keep intermediate values smaller
    static long lcm(long a, long b) {
        return (a / gcd(a, b)) * b;
    }

    // 1. Brute force: loop m from 1 to N and count if any d_i divides m
    static long countBruteForce(long n, int[] divisors) {
        long count = 0;
        for (long m = 1; m <= n; m++) {
            boolean divisible = false;
            for (int i = 0; i < divisors.length; i++) {
                if (m % divisors[i] == 0) {
                    divisible = true;
                    break;
                }
            }
            if (divisible) {
                count++;
            }
        }
        return count;
    }

    // 2. Inclusion-exclusion using lcm across all 2^k - 1 nonempty subsets
    static long countInclusionExclusionLcm(long n, int[] divisors) {
        int k = divisors.length;
        int totalMasks = 1 << k;
        long total = 0;

        for (int mask = 1; mask < totalMasks; mask++) {
            long currentLcm = 1;
            int subsetSize = 0;

            for (int i = 0; i < k; i++) {
                if ((mask & (1 << i)) != 0) {
                    subsetSize++;
                    if (subsetSize == 1) {
                        currentLcm = divisors[i];
                    } else {
                        currentLcm = lcm(currentLcm, divisors[i]);
                    }
                }
            }

            long term = n / currentLcm;
            if (subsetSize % 2 == 1) {
                total += term;
            } else {
                total -= term;
            }
        }
        return total;
    }

    // 3. Mistake version: inclusion-exclusion using subset product instead of lcm
    static long countInclusionExclusionProduct(long n, int[] divisors) {
        int k = divisors.length;
        int totalMasks = 1 << k;
        long total = 0;

        for (int mask = 1; mask < totalMasks; mask++) {
            long prod = 1;
            int subsetSize = 0;

            for (int i = 0; i < k; i++) {
                if ((mask & (1 << i)) != 0) {
                    subsetSize++;
                    prod *= divisors[i];
                }
            }

            long term = n / prod;
            if (subsetSize % 2 == 1) {
                total += term;
            } else {
                total -= term;
            }
        }
        return total;
    }

    static void runCase(String label, long n, int[] divisors) {
        System.out.println("=== " + label + " ===");
        System.out.println("N = " + n + ", divisors = " + Arrays.toString(divisors));
        System.out.println("Brute force                 : " + countBruteForce(n, divisors));
        System.out.println("Inclusion-exclusion (lcm)   : " + countInclusionExclusionLcm(n, divisors));
        System.out.println("Inclusion-exclusion (product): " + countInclusionExclusionProduct(n, divisors));
        System.out.println();
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        runCase("Table Case 1", 1000, new int[] {2, 3, 5});
        runCase("Table Case 2", 1000, new int[] {4, 6, 10});
        runCase("Table Case 3", 1000000, new int[] {6, 10, 15});
        runCase("Table Case 4", 500, new int[] {7, 11, 13, 17});

        int d1 = 0;
        int d2 = 7;
        int d3 = 1;
        runCase("Personal Test (ID 24770719)", 10000 + 719, new int[] {2 + d1, 3 + d2, 5 + d3});
    }
}