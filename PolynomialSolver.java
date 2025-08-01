import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;

public class PolynomialSolver {

    public static void main(String[] args) {
        try {
            // 1. Load JSON file
            JSONParser parser = new JSONParser();
            JSONObject json = (JSONObject) parser.parse(new FileReader("input.json"));

            JSONObject keys = (JSONObject) json.get("keys");
            long n = (Long) keys.get("n");
            long k = (Long) keys.get("k");

            int degree = (int) k - 1;

            List<Integer> xList = new ArrayList<>();
            List<BigInteger> yList = new ArrayList<>();

            // 2. Parse x and decoded y values
            for (Object key : json.keySet()) {
                if (key.equals("keys")) continue;

                int x = Integer.parseInt((String) key);
                JSONObject valueObj = (JSONObject) json.get(key);

                int base = Integer.parseInt((String) valueObj.get("base"));
                String value = (String) valueObj.get("value");

                BigInteger y = new BigInteger(value, base);
                xList.add(x);
                yList.add(y);
            }

            // Use only first k entries
            BigInteger[][] matrix = new BigInteger[(int) k][(int) k];
            BigInteger[] result = new BigInteger[(int) k];

            for (int i = 0; i < k; i++) {
                int x = xList.get(i);
                BigInteger y = yList.get(i);
                result[i] = y;

                for (int j = 0; j <= degree; j++) {
                    matrix[i][j] = BigInteger.valueOf(x).pow(j);
                }
            }

            // 3. Solve system: matrix * coefficients = result
            BigInteger[] coefficients = solveGaussian(matrix, result);

            System.out.println("Polynomial coefficients (from c to a):");
            for (int i = 0; i < coefficients.length; i++) {
                System.out.println("Coefficient for x^" + i + " = " + coefficients[i]);
            }

            System.out.println("\nSecret value (c) is: " + coefficients[0]); // c is the constant term

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Gaussian Elimination for solving BigInteger linear system
    public static BigInteger[] solveGaussian(BigInteger[][] A, BigInteger[] b) {
        int n = b.length;

        for (int p = 0; p < n; p++) {
            // Find pivot
            int max = p;
            for (int i = p + 1; i < n; i++) {
                if (A[i][p].abs().compareTo(A[max][p].abs()) > 0) {
                    max = i;
                }
            }

            // Swap rows
            BigInteger[] temp = A[p];
            A[p] = A[max];
            A[max] = temp;

            BigInteger t = b[p];
            b[p] = b[max];
            b[max] = t;

            // Eliminate
            for (int i = p + 1; i < n; i++) {
                BigInteger alpha = A[i][p].divide(A[p][p]);
                b[i] = b[i].subtract(alpha.multiply(b[p]));
                for (int j = p; j < n; j++) {
                    A[i][j] = A[i][j].subtract(alpha.multiply(A[p][j]));
                }
            }
        }

        // Back substitution
        BigInteger[] x = new BigInteger[n];
        for (int i = n - 1; i >= 0; i--) {
            BigInteger sum = BigInteger.ZERO;
            for (int j = i + 1; j < n; j++) {
                sum = sum.add(A[i][j].multiply(x[j]));
            }
            x[i] = (b[i].subtract(sum)).divide(A[i][i]);
        }

        return x;
    }
}
