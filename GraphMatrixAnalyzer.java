import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GraphMatrixAnalyzer {

    // Print required banner on line 1 using name, student ID 24770719, keyword, and live clock
    static void printBanner(String keyword) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("CS241 | Shareen Antoine | 24770719 | " + keyword + " | " + now);
    }

    // Degree of each vertex i (0..n-1): sum of row i in adjacency matrix A
    static int[] vertexDegrees(int[][] a) {
        int n = a.length;
        int[] deg = new int[n];
        for (int i = 0; i < n; i++) {
            int sum = 0;
            for (int j = 0; j < n; j++) {
                sum += a[i][j];
            }
            deg[i] = sum;
        }
        return deg;
    }

    // Standard matrix product C = A * B using three nested loops
    static int[][] multiplyMatrices(int[][] a, int[][] b) {
        int n = a.length;
        int[][] c = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int sum = 0;
                for (int k = 0; k < n; k++) {
                    sum += a[i][k] * b[k][j];
                }
                c[i][j] = sum;
            }
        }
        return c;
    }

    // Compute A^k for k >= 1 by repeated matrix multiplication
    static int[][] matrixPower(int[][] a, int k) {
        int n = a.length;
        int[][] result = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                result[i][j] = a[i][j];
            }
        }
        for (int step = 2; step <= k; step++) {
            result = multiplyMatrices(result, a);
        }
        return result;
    }

    // Number of triangles in a simple graph = trace(A^3) / 6
    static int countTrianglesSimple(int[][] a3) {
        int trace = 0;
        for (int i = 0; i < a3.length; i++) {
            trace += a3[i][i];
        }
        return trace / 6;
    }

    // Check connectivity by placing 1s on diagonal of A and running Warshall's algorithm
    static boolean isConnectedWarshall(int[][] a) {
        int n = a.length;
        int[][] reach = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                reach[i][j] = (i == j || a[i][j] > 0) ? 1 : 0;
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (reach[i][k] == 1 && reach[k][j] == 1) {
                        reach[i][j] = 1;
                    }
                }
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (reach[i][j] == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    // Euler status from odd-degree vertex count (assuming connected)
    static String eulerStatus(int[] degrees) {
        List<Integer> oddVertices = new ArrayList<Integer>();
        for (int i = 0; i < degrees.length; i++) {
            if (degrees[i] % 2 != 0) {
                oddVertices.add(i + 1);
            }
        }
        if (oddVertices.size() == 0) {
            return "Euler circuit (0 odd-degree vertices)";
        }
        if (oddVertices.size() == 2) {
            return "Euler path but no circuit (odd-degree vertices: "
                    + oddVertices.get(0) + " and " + oddVertices.get(1) + ")";
        }
        return "Neither Euler circuit nor Euler path (" + oddVertices.size() + " odd-degree vertices)";
    }

    static void printMatrix(String title, int[][] m) {
        System.out.println(title + ":");
        for (int i = 0; i < m.length; i++) {
            StringBuilder row = new StringBuilder("  ");
            for (int j = 0; j < m[i].length; j++) {
                if (j > 0) {
                    row.append(" ");
                }
                row.append(m[i][j]);
            }
            System.out.println(row.toString());
        }
    }

    static void analyzeGraph(String label, int[][] a, boolean isSimple,
                             int walkI, int walkJ, int walkLength, boolean printMatrices) {
        int n = a.length;
        int[] deg = vertexDegrees(a);
        int[][] a2 = multiplyMatrices(a, a);
        int[][] a3 = multiplyMatrices(a2, a);
        int[][] ak = (walkLength == 1) ? a : (walkLength == 2) ? a2 : (walkLength == 3) ? a3 : matrixPower(a, walkLength);

        System.out.println("=== " + label + " (n=" + n + ") ===");
        if (printMatrices) {
            printMatrix("Adjacency matrix A", a);
        }

        StringBuilder degLine = new StringBuilder("Degrees              : ");
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                degLine.append(", ");
            }
            degLine.append("v").append(i + 1).append("=").append(deg[i]);
        }
        System.out.println(degLine.toString());

        if (printMatrices) {
            printMatrix("A^2", a2);
            printMatrix("A^3", a3);
        }

        if (isSimple) {
            System.out.println("Triangles            : " + countTrianglesSimple(a3));
        } else {
            System.out.println("Triangles            : skipped (multigraph / parallel edges)");
        }

        System.out.println("Walks length " + walkLength + " (" + walkI + " -> " + walkJ + "): "
                + ak[walkI - 1][walkJ - 1]);
        System.out.println("Connected            : " + (isConnectedWarshall(a) ? "yes" : "no"));
        System.out.println("Euler classification : " + eulerStatus(deg));
        System.out.println();
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        // G1 (5 vertices, simple graph)
        int[][] g1 = {
            {0, 1, 1, 0, 0},
            {1, 0, 1, 1, 0},
            {1, 1, 0, 1, 1},
            {0, 1, 1, 0, 1},
            {0, 0, 1, 1, 0}
        };
        analyzeGraph("G1", g1, true, 1, 1, 4, false);

        // G2 (6 vertices, simple graph)
        int[][] g2 = {
            {0, 1, 0, 0, 0, 0},
            {1, 0, 1, 0, 0, 0},
            {0, 1, 0, 0, 0, 0},
            {0, 0, 0, 0, 1, 1},
            {0, 0, 0, 1, 0, 1},
            {0, 0, 0, 1, 1, 0}
        };
        analyzeGraph("G2", g2, true, 1, 3, 2, false);

        // K: Bridges of Konigsberg (4 vertices, parallel edges -> skip triangle count)
        int[][] kGraph = {
            {0, 2, 2, 1},
            {2, 0, 0, 1},
            {2, 0, 0, 1},
            {1, 1, 1, 0}
        };
        analyzeGraph("K (Konigsberg)", kGraph, false, 1, 4, 2, false);

        // Personal test case (ID 24770719, D = 719): edge between i != j iff (i*j + D) % 3 != 0
        int d = 719;
        int nPersonal = 6;
        int[][] personalA = new int[nPersonal][nPersonal];
        for (int i = 1; i <= nPersonal; i++) {
            for (int j = 1; j <= nPersonal; j++) {
                if (i != j && ((i * j + d) % 3 != 0)) {
                    personalA[i - 1][j - 1] = 1;
                }
            }
        }
        analyzeGraph("Personal Test (ID 24770719)", personalA, true, 3, 6, 3, true);
    }
}