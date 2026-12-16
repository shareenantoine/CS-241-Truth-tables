import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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

    static void inspectGraphCore(String label, int[][] a, boolean isSimple, int walkI, int walkJ, int walkLength) {
        int n = a.length;
        int[] deg = vertexDegrees(a);
        int[][] a2 = multiplyMatrices(a, a);
        int[][] a3 = multiplyMatrices(a2, a);
        int[][] ak = (walkLength == 1) ? a : (walkLength == 2) ? a2 : (walkLength == 3) ? a3 : matrixPower(a, walkLength);

        System.out.println("=== " + label + " (n=" + n + ") ===");
        StringBuilder degLine = new StringBuilder("Degrees   : ");
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                degLine.append(", ");
            }
            degLine.append("v").append(i + 1).append("=").append(deg[i]);
        }
        System.out.println(degLine.toString());

        if (isSimple) {
            System.out.println("Triangles : " + countTrianglesSimple(a3));
        } else {
            System.out.println("Triangles : skipped (multigraph / parallel edges)");
        }
        System.out.println("Walks len " + walkLength + " (" + walkI + " -> " + walkJ + "): " + ak[walkI - 1][walkJ - 1]);
        System.out.println();
    }

    public static void main(String[] args) {
        printBanner("CURRENT_KEYWORD");

        int[][] g1 = {
            {0, 1, 1, 0, 0},
            {1, 0, 1, 1, 0},
            {1, 1, 0, 1, 1},
            {0, 1, 1, 0, 1},
            {0, 0, 1, 1, 0}
        };
        inspectGraphCore("G1", g1, true, 1, 1, 4);

        int[][] g2 = {
            {0, 1, 0, 0, 0, 0},
            {1, 0, 1, 0, 0, 0},
            {0, 1, 0, 0, 0, 0},
            {0, 0, 0, 0, 1, 1},
            {0, 0, 0, 1, 0, 1},
            {0, 0, 0, 1, 1, 0}
        };
        inspectGraphCore("G2", g2, true, 1, 3, 2);

        int[][] kGraph = {
            {0, 2, 2, 1},
            {2, 0, 0, 1},
            {2, 0, 0, 1},
            {1, 1, 1, 0}
        };
        inspectGraphCore("K (Konigsberg)", kGraph, false, 1, 4, 2);
    }
}