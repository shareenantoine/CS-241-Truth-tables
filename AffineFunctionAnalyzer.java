import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AffineFunctionAnalyzer {

    // Print required banner on line 1 using name, student ID 24770719, keyword, and live clock
    static void printBanner(String keyword) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("CS241 | Shareen Antoine | 24770719 | " + keyword + " | " + now);
    }

    // Build function table f[x] = (a*x + b) mod n for x = 0..n-1 using floorMod for negatives
    static int[] buildTable(int n, int a, int b) {
        int[] f = new int[n];
        for (int x = 0; x < n; x++) {
            long raw = (long) a * x + b;
            f[x] = Math.floorMod(raw, n);
        }
        return f;
    }

    // Count distinct output values in f[0..n-1]
    static int distinctValueCount(int[] f) {
        int n = f.length;
        boolean[] seen = new boolean[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            int val = f[i];
            if (!seen[val]) {
                seen[val] = true;
                count++;
            }
        }
        return count;
    }

    static String formatRangeElements(int[] f) {
        int n = f.length;
        boolean[] seen = new boolean[n];
        List<String> elems = new ArrayList<String>();
        for (int i = 0; i < n; i++) {
            if (!seen[f[i]]) {
                seen[f[i]] = true;
                elems.add(Integer.toString(f[i]));
            }
        }
        return "{" + String.join(", ", elems) + "}";
    }

    static String formatIntArray(int[] arr) {
        List<String> items = new ArrayList<String>();
        for (int i = 0; i < arr.length; i++) {
            items.add(Integer.toString(arr[i]));
        }
        return String.join(", ", items);
    }

    static void inspectTableAndInjectivity(String label, int n, int a, int b) {
        int[] f = buildTable(n, a, b);
        int distinct = distinctValueCount(f);
        boolean isBijection = (distinct == n);

        System.out.println("=== " + label + " (n=" + n + ", a=" + a + ", b=" + b + ") ===");
        System.out.println("f(0.." + (n - 1) + ")           : " + formatIntArray(f));
        if (isBijection) {
            System.out.println("One-to-one / onto   : yes / yes (bijection)");
        } else {
            System.out.println("One-to-one / onto   : no / no");
            System.out.println("Range & size         : " + formatRangeElements(f) + ", size " + distinct);
        }
        System.out.println();
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        inspectTableAndInjectivity("Test 1", 12, 5, 3);
        inspectTableAndInjectivity("Test 2", 12, 4, 1);
    }
}