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

    static List<String> formatPairsFromMatrix(List<String> elements, int[][] mat) {
        List<String> list = new ArrayList<String>();
        int n = elements.size();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (mat[i][j] == 1) {
                    list.add("(" + elements.get(i) + "," + elements.get(j) + ")");
                }
            }
        }
        return list;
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

    static void printEquivalenceClasses(List<String> elements, int[][] m) {
        int n = elements.size();
        boolean[] visited = new boolean[n];
        List<String> classes = new ArrayList<String>();

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                List<String> eqClass = new ArrayList<String>();
                for (int j = 0; j < n; j++) {
                    if (m[i][j] == 1) {
                        visited[j] = true;
                        eqClass.add(elements.get(j));
                    }
                }
                classes.add("{" + String.join(", ", eqClass) + "}");
            }
        }
        System.out.println("Equivalence classes  : " + String.join(", ", classes));
    }

    static void printHasseDetails(List<String> elements, int[][] m) {
        int n = elements.size();
        List<String> hasseEdges = new ArrayList<String>();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j && m[i][j] == 1) {
                    boolean hasMiddle = false;
                    for (int z = 0; z < n; z++) {
                        if (z != i && z != j && m[i][z] == 1 && m[z][j] == 1) {
                            hasMiddle = true;
                            break;
                        }
                    }
                    if (!hasMiddle) {
                        hasseEdges.add(elements.get(i) + "-" + elements.get(j));
                    }
                }
            }
        }

        List<String> minimal = new ArrayList<String>();
        List<String> maximal = new ArrayList<String>();
        for (int i = 0; i < n; i++) {
            boolean hasSmaller = false;
            boolean hasLarger = false;
            for (int other = 0; other < n; other++) {
                if (other != i && m[other][i] == 1) {
                    hasSmaller = true;
                }
                if (other != i && m[i][other] == 1) {
                    hasLarger = true;
                }
            }
            if (!hasSmaller) {
                minimal.add(elements.get(i));
            }
            if (!hasLarger) {
                maximal.add(elements.get(i));
            }
        }

        System.out.println("Partial order Hasse  : " + String.join(", ", hasseEdges));
        System.out.println("Minimal elements     : " + minimal + " | Maximal elements: " + maximal);
    }

    static void analyzeRelation(String label, List<String> elements, List<String[]> pairs, boolean showPairs) {
        int[][] m = buildMatrix(elements, pairs);
        boolean refl = isReflexive(m);
        boolean sym = isSymmetric(m);
        boolean anti = isAntisymmetric(m);
        boolean trans = isTransitive(m);

        List<String> props = new ArrayList<String>();
        if (refl) {
            props.add("reflexive");
        }
        if (sym) {
            props.add("symmetric");
        }
        if (anti) {
            props.add("antisymmetric");
        }
        if (trans) {
            props.add("transitive");
        }

        int[][] w = warshallClosure(m);
        List<String> added = addedPairs(elements, m, w);

        System.out.println("=== " + label + " ===");
        System.out.println("Set S                : " + elements);
        if (showPairs) {
            System.out.println("Relation R           : " + formatPairsFromMatrix(elements, m));
        }
        System.out.println("Properties           : " + (props.isEmpty() ? "none" : String.join(", ", props)));
        System.out.println("Closure adds         : " + (added.isEmpty() ? "nothing" : added));
        if (showPairs) {
            System.out.println("Transitive closure   : " + formatPairsFromMatrix(elements, w));
        }

        if (refl && sym && trans) {
            printEquivalenceClasses(elements, m);
        }
        if (refl && anti && trans) {
            printHasseDetails(elements, m);
        }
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

        // R1
        analyzeRelation("R1",
                Arrays.asList("1", "2", "3", "4"),
                pairsFromArray(new String[][] {
                    {"1", "1"}, {"2", "2"}, {"3", "3"}, {"4", "4"},
                    {"1", "2"}, {"2", "1"}, {"3", "4"}, {"4", "3"}
                }),
                false);

        // R2 (handwritten Warshall matrices W0..W4 required for handwritten trace)
        analyzeRelation("R2",
                Arrays.asList("1", "2", "3", "4"),
                pairsFromArray(new String[][] {
                    {"1", "2"}, {"2", "3"}, {"3", "4"}
                }),
                false);

        // R3: x divides y on {1, 2, 3, 6, 12}
        List<String> s3 = Arrays.asList("1", "2", "3", "6", "12");
        List<String[]> p3 = new ArrayList<String[]>();
        for (int i = 0; i < s3.size(); i++) {
            for (int j = 0; j < s3.size(); j++) {
                int x = Integer.parseInt(s3.get(i));
                int y = Integer.parseInt(s3.get(j));
                if (y % x == 0) {
                    p3.add(new String[] {s3.get(i), s3.get(j)});
                }
            }
        }
        analyzeRelation("R3 (Divisibility)", s3, p3, false);

        // R4
        analyzeRelation("R4",
                Arrays.asList("a", "b", "c", "d", "e"),
                pairsFromArray(new String[][] {
                    {"a", "b"}, {"b", "c"}, {"c", "a"}, {"d", "e"}
                }),
                false);

        // Personal test case (ID 24770719, D = 0719): i*(d1+1) + j*(d2+1) + d3 divisible by 4
        int d1 = 0;
        int d2 = 7;
        int d3 = 1;
        List<String> sPersonal = Arrays.asList("1", "2", "3", "4", "5", "6");
        List<String[]> pPersonal = new ArrayList<String[]>();
        for (int i = 1; i <= 6; i++) {
            for (int j = 1; j <= 6; j++) {
                int expr = i * (d1 + 1) + j * (d2 + 1) + d3;
                if (expr % 4 == 0) {
                    pPersonal.add(new String[] {Integer.toString(i), Integer.toString(j)});
                }
            }
        }
        analyzeRelation("Personal Test (ID 24770719)", sPersonal, pPersonal, true);
    }
}