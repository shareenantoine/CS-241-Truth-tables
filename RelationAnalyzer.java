import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RelationAnalyzer {

    // Print required banner on line 1 using name, student ID 24770719, keyword, and live clock
    static void printBanner(String keyword) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("CS241 | Shareen Antoine | 24770719 | " + keyword + " | " + now);
    }

    // Build 0/1 adjacency matrix M from elements list S and ordered pairs
    static int[][] buildMatrix(List<String> elements, List<String[]> pairs) {
        int n = elements.size();
        Map<String, Integer> indexMap = new HashMap<String, Integer>();
        for (int i = 0; i < n; i++) {
            indexMap.put(elements.get(i), i);
        }
        int[][] m = new int[n][n];
        for (int p = 0; p < pairs.size(); p++) {
            String[] pair = pairs.get(p);
            int i = indexMap.get(pair[0]);
            int j = indexMap.get(pair[1]);
            m[i][j] = 1;
        }
        return m;
    }

    static boolean isReflexive(int[][] m) {
        for (int i = 0; i < m.length; i++) {
            if (m[i][i] != 1) {
                return false;
            }
        }
        return true;
    }

    static boolean isSymmetric(int[][] m) {
        int n = m.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (m[i][j] != m[j][i]) {
                    return false;
                }
            }
        }
        return true;
    }

    static boolean isAntisymmetric(int[][] m) {
        int n = m.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j && m[i][j] == 1 && m[j][i] == 1) {
                    return false;
                }
            }
        }
        return true;
    }

    static boolean isTransitive(int[][] m) {
        int n = m.length;
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < n; k++) {
                if (m[i][k] == 1) {
                    for (int j = 0; j < n; j++) {
                        if (m[k][j] == 1 && m[i][j] != 1) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    // Warshall's algorithm: k MUST be the outermost loop
    static int[][] warshallClosure(int[][] m) {
        int n = m.length;
        int[][] w = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                w[i][j] = m[i][j];
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (w[i][k] == 1 && w[k][j] == 1) {
                        w[i][j] = 1;
                    }
                }
            }
        }
        return w;
    }

    static List<String> addedPairs(List<String> elements, int[][] m, int[][] w) {
        List<String> added = new ArrayList<String>();
        int n = elements.size();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (m[i][j] == 0 && w[i][j] == 1) {
                    added.add("(" + elements.get(i) + "," + elements.get(j) + ")");
                }
            }
        }
        return added;
    }

    static void inspectBasic(String label, List<String> elements, List<String[]> pairs) {
        int[][] m = buildMatrix(elements, pairs);
        List<String> props = new ArrayList<String>();
        if (isReflexive(m)) props.add("reflexive");
        if (isSymmetric(m)) props.add("symmetric");
        if (isAntisymmetric(m)) props.add("antisymmetric");
        if (isTransitive(m)) props.add("transitive");

        int[][] w = warshallClosure(m);
        List<String> added = addedPairs(elements, m, w);

        System.out.println("=== " + label + " ===");
        System.out.println("Properties   : " + String.join(", ", props));
        System.out.println("Closure adds : " + (added.isEmpty() ? "nothing" : added));
        System.out.println();
    }

    static List<String[]> pairsFromArray(String[][] raw) {
        List<String[]> list = new ArrayList<String[]>();
        for (int i = 0; i < raw.length; i++) {
            list.add(raw[i]);
        }
        return list;
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        inspectBasic("R1",
                Arrays.asList("1", "2", "3", "4"),
                pairsFromArray(new String[][] {
                    {"1", "1"}, {"2", "2"}, {"3", "3"}, {"4", "4"},
                    {"1", "2"}, {"2", "1"}, {"3", "4"}, {"4", "3"}
                }));

        inspectBasic("R2",
                Arrays.asList("1", "2", "3", "4"),
                pairsFromArray(new String[][] {
                    {"1", "2"}, {"2", "3"}, {"3", "4"}
                }));
    }
}