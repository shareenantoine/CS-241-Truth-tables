import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class CombinationsPermutations {

    // Print required banner on line 1 using name, student ID 24770719, keyword, and live clock
    static void printBanner(String keyword) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("CS241 | Shareen Antoine | 24770719 | " + keyword + " | " + now);
    }

    // Factorial helper using BigInteger
    static BigInteger factorial(int m) {
        BigInteger res = BigInteger.ONE;
        for (int i = 2; i <= m; i++) {
            res = res.multiply(BigInteger.valueOf(i));
        }
        return res;
    }

    // C(n, r) = n! / (r! * (n - r)!)
    static BigInteger nCrFormula(int n, int r) {
        if (r < 0 || r > n) {
            return BigInteger.ZERO;
        }
        return factorial(n).divide(factorial(r).multiply(factorial(n - r)));
    }

    // Part (a): Generate all r-combinations of {1..n} in lexicographic order
    static void generateCombinations(int n, int r, boolean printAll) {
        int[] c = new int[r];
        for (int i = 0; i < r; i++) {
            c[i] = i + 1;
        }

        long count = 0;
        String first = Arrays.toString(c);
        String last = first;

        while (true) {
            count++;
            last = Arrays.toString(c);
            if (printAll) {
                System.out.println("  " + last);
            }

            int i = r - 1;
            while (i >= 0 && c[i] == n - r + i + 1) {
                i--;
            }
            if (i < 0) {
                break;
            }
            c[i]++;
            for (int j = i + 1; j < r; j++) {
                c[j] = c[j - 1] + 1;
            }
        }

        if (!printAll) {
            System.out.println("  First: " + first + " | Last: " + last);
        }
        System.out.println("  Generated count: " + count + " | Formula C(" + n + ", " + r + "): " + nCrFormula(n, r));
        System.out.println();
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        System.out.println("=== Part (a): Combinations (n = 5, r = 3) ===");
        generateCombinations(5, 3, true);
    }
}