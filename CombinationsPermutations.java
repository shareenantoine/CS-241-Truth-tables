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

    // Own factorial function using BigInteger so 11! and larger fit cleanly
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
    static void generateCombinations(String label, int n, int r, boolean printAll) {
        int[] c = new int[r];
        for (int i = 0; i < r; i++) {
            c[i] = i + 1;
        }

        long count = 0;
        String first = Arrays.toString(c);
        String last = first;

        System.out.println("--- " + label + " (n = " + n + ", r = " + r + ") ---");
        while (true) {
            count++;
            last = Arrays.toString(c);
            if (printAll) {
                System.out.println("  " + last);
            }

            // Find rightmost index i where c[i] can increase without exceeding n - r + i + 1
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

    // Multinomial formula n! / (n_1! * n_2! * ... * n_k!) using letter frequencies
    static BigInteger multinomialFormula(String word) {
        int[] freq = new int[26];
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (ch >= 'A' && ch <= 'Z') {
                freq[ch - 'A']++;
            }
        }
        BigInteger denom = BigInteger.ONE;
        for (int i = 0; i < 26; i++) {
            if (freq[i] > 1) {
                denom = denom.multiply(factorial(freq[i]));
            }
        }
        return factorial(word.length()).divide(denom);
    }

    // Advance char array to next lexicographic arrangement; returns false when done
    static boolean nextPermutation(char[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) {
            i--;
        }
        if (i < 0) {
            return false;
        }
        int j = a.length - 1;
        while (a[j] <= a[i]) {
            j--;
        }
        char temp = a[i];
        a[i] = a[j];
        a[j] = temp;

        int left = i + 1;
        int right = a.length - 1;
        while (left < right) {
            char swapTemp = a[left];
            a[left] = a[right];
            a[right] = swapTemp;
            left++;
            right--;
        }
        return true;
    }

    // Part (b): Generate all distinct lexicographic arrangements of word
    static void generateArrangements(String label, String word, boolean printAll) {
        char[] arr = word.toCharArray();
        Arrays.sort(arr);

        long count = 0;
        String first = new String(arr);
        String last = first;

        System.out.println("--- " + label + " (" + word + ") ---");
        do {
            count++;
            last = new String(arr);
            if (printAll) {
                System.out.println("  " + last);
            }
        } while (nextPermutation(arr));

        if (!printAll) {
            System.out.println("  First: " + first + " | Last: " + last);
        }
        System.out.println("  Distinct count: " + count + " | Formula: " + multinomialFormula(word));
        System.out.println();
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        System.out.println("=== Part (a): Combinations ===");
        generateCombinations("Table Test 1", 5, 3, true);
        generateCombinations("Table Test 2", 7, 3, false);

        int d1 = 0;
        int d2 = 7;
        int personalN = 6 + (d1 % 3);
        int personalR = 2 + (d2 % 3);
        generateCombinations("Personal Test (ID 24770719)", personalN, personalR, false);

        System.out.println("=== Part (b): Arrangements ===");
        generateArrangements("Table Test 1", "ABCD", true);
        generateArrangements("Table Test 2", "BANANA", false);
        generateArrangements("Table Test 3", "MISSISSIPPI", false);
        generateArrangements("Personal Last Name (ID 24770719)", "ANTOINE", false);
    }
}