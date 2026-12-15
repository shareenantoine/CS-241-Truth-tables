import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BirthdayProblem {

    // Print required banner on line 1 using name, ID 24770719, keyword, and live clock
    static void printBanner(String keyword) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("CS241 | Shareen Antoine | 24770719 | " + keyword + " | " + now);
    }

    // Exact probability of at least one shared birthday among n people (one factor at a time)
    static double exactProbability(int n) {
        if (n <= 1) {
            return 0.0;
        }
        if (n > 365) {
            return 1.0;
        }
        double noMatch = 1.0;
        for (int i = 0; i < n; i++) {
            noMatch *= (365.0 - i) / 365.0;
        }
        return 1.0 - noMatch;
    }

    // Smallest group size n for which exact probability exceeds 0.5
    static int smallestNExceedingHalf() {
        int n = 1;
        while (exactProbability(n) <= 0.5) {
            n++;
        }
        return n;
    }

    // Expected number of pairs sharing a birthday: C(n, 2) / 365
    static double expectedSharedPairs(int n) {
        long pairs = (long) n * (n - 1) / 2;
        return (double) pairs / 365.0;
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        int[] tableNs = {10, 20, 23, 30};
        for (int i = 0; i < tableNs.length; i++) {
            int n = tableNs[i];
            System.out.printf("n = %2d | exact = %.4f | expected pairs = %.4f%n",
                    n, exactProbability(n), expectedSharedPairs(n));
        }

        int thresholdN = smallestNExceedingHalf();
        System.out.printf("Smallest n > 0.5: %d (exact = %.4f)%n",
                thresholdN, exactProbability(thresholdN));
    }
}