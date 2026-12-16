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

    // Compute inverse table inv where inv[f[x]] = x (valid when f is a bijection)
    static int[] inverseTable(int[] f) {
        int n = f.length;
        int[] inv = new int[n];
        for (int x = 0; x < n; x++) {
            inv[f[x]] = x;
        }
        return inv;
    }

    // Format f as a product of disjoint cycles, including fixed points of length 1
    static String disjointCyclesString(int[] f) {
        int n = f.length;
        boolean[] visited = new boolean[n];
        StringBuilder out = new StringBuilder();

        for (int start = 0; start < n; start++) {
            if (!visited[start]) {
                out.append("(");
                int curr = start;
                boolean first = true;
                while (!visited[curr]) {
                    visited[curr] = true;
                    if (!first) {
                        out.append(" ");
                    }
                    out.append(curr);
                    first = false;
                    curr = f[curr];
                }
                out.append(")");
            }
        }
        return out.toString();
    }

    // Euler's totient phi(n) via prime trial division
    static int eulerPhi(int n) {
        int result = n;
        int temp = n;
        for (int p = 2; p * p <= temp; p++) {
            if (temp % p == 0) {
                while (temp % p == 0) {
                    temp /= p;
                }
                result -= result / p;
            }
        }
        if (temp > 1) {
            result -= result / temp;
        }
        return result;
    }

    // Count how many a in 0..n-1 make f(x) = (a*x + 0) mod n a bijection
    static int countBijectiveMultipliers(int n) {
        int count = 0;
        for (int a = 0; a < n; a++) {
            int[] table = buildTable(n, a, 0);
            if (distinctValueCount(table) == n) {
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

    static void analyzeCase(String label, int n, int a, int b) {
        int[] f = buildTable(n, a, b);
        int distinct = distinctValueCount(f);
        boolean isBijection = (distinct == n);

        System.out.println("=== " + label + " (n=" + n + ", a=" + a + ", b=" + b + ") ===");
        System.out.println("f(0.." + (n - 1) + ")           : " + formatIntArray(f));

        if (isBijection) {
            System.out.println("One-to-one / onto   : yes / yes (bijection)");
            int[] inv = inverseTable(f);
            System.out.println("f^-1 table           : " + formatIntArray(inv));
            System.out.println("Disjoint cycles      : " + disjointCyclesString(f));
        } else {
            System.out.println("One-to-one / onto   : no / no");
            System.out.println("Range & size         : " + formatRangeElements(f) + ", size " + distinct);
        }

        int bijectiveCount = countBijectiveMultipliers(n);
        int phiN = eulerPhi(n);
        System.out.println("Bijective a count    : " + bijectiveCount + " (phi(" + n + ") = " + phiN + ")");
        System.out.println();
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        analyzeCase("Test 1", 12, 5, 3);
        analyzeCase("Test 2", 12, 4, 1);
        analyzeCase("Test 3", 10, 7, 2);
        analyzeCase("Test 4", 9, 3, 0);

        // Affine cipher reference n = 26 check
        int phi26 = eulerPhi(26);
        System.out.println("=== Affine Cipher Reference (n=26) ===");
        System.out.println("Bijective a count    : " + countBijectiveMultipliers(26) + " (phi(26) = " + phi26 + ")");
        System.out.println();

        // Personal test case (ID 24770719, D = 0719: d1=0, d3=1, d4=9)
        int d = 719;
        int d1 = 0;
        int d3 = 1;
        int d4 = 9;
        int nPersonal = 20 + (d % 17);
        int aPersonal = 2 + ((10 * d3 + d4) % (nPersonal - 2));
        int bPersonal = d1;
        analyzeCase("Personal Test (ID 24770719)", nPersonal, aPersonal, bPersonal);
    }
}