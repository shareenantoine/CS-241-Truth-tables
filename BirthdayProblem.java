import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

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

    // Simulate T trials of n random birthdays in 0..364 using a fresh boolean[365] per trial
    static double simulateProbability(int n, int trials, Random rng) {
        int matchTrials = 0;
        for (int t = 0; t < trials; t++) {
            boolean[] seen = new boolean[365];
            boolean foundRepeat = false;
            for (int person = 0; person < n; person++) {
                int day = rng.nextInt(365);
                if (seen[day]) {
                    foundRepeat = true;
                    break;
                }
                seen[day] = true;
            }
            if (foundRepeat) {
                matchTrials++;
            }
        }
        return (double) matchTrials / trials;
    }

    // Expected number of pairs sharing a birthday: C(n, 2) / 365
    static double expectedSharedPairs(int n) {
        long pairs = (long) n * (n - 1) / 2;
        return (double) pairs / 365.0;
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        int d = 719;
        Random rng = new Random(d);

        int[] tableNs = {10, 20, 23, 30};
        for (int i = 0; i < tableNs.length; i++) {
            int n = tableNs[i];
            System.out.printf("n = %2d | exact = %.4f | expected pairs = %.4f%n",
                    n, exactProbability(n), expectedSharedPairs(n));
        }

        int thresholdN = smallestNExceedingHalf();
        System.out.printf("Smallest n > 0.5: %d (exact = %.4f)%n%n",
                thresholdN, exactProbability(thresholdN));

        int[] trialCounts = {100, 1000, 10000};
        for (int i = 0; i < trialCounts.length; i++) {
            int t = trialCounts[i];
            System.out.printf("n = 23, T = %5d | simulated = %.4f | exact = %.4f%n",
                    t, simulateProbability(23, t, rng), exactProbability(23));
        }
        System.out.println();

        int personalN = 15 + (d % 30);
        Random personalRng = new Random(d);
        System.out.printf("Personal Test (n = %d): exact = %.4f | simulated (T = 10,000) = %.4f | expected pairs = %.4f%n",
                personalN, exactProbability(personalN), simulateProbability(personalN, 10000, personalRng),
                expectedSharedPairs(personalN));
    }
}
