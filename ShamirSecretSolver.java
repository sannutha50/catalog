import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.JSONObject;
import org.json.JSONTokener;

public class ShamirSecretSolver {

    // Large prime number for finite field
    private static final BigInteger PRIME = new BigInteger("208351617316091241234326746312124448251235562226470491514186331217050270460481");

    public static void main(String[] args) throws Exception {
        // Read JSON from file
        FileReader reader = new FileReader("input2.json"); // <- Make sure this file exists in the same directory
        JSONObject obj = new JSONObject(new JSONTokener(reader));

        int k = obj.getJSONObject("keys").getInt("k");

        List<BigInteger[]> points = new ArrayList<>();

        for (String key : obj.keySet()) {
            if (key.equals("keys")) continue;

            JSONObject entry = obj.getJSONObject(key);
            int base = Integer.parseInt(entry.getString("base"));
            String value = entry.getString("value");

            BigInteger x = new BigInteger(key);                     // x-coordinate
            BigInteger y = new BigInteger(value, base);             // y-coordinate (converted from base)
            points.add(new BigInteger[]{x, y});
        }

        // Sort points by x (not strictly necessary, but good practice)
        points.sort(Comparator.comparing(o -> o[0]));

        // Reconstruct the secret using first k points
        BigInteger secret = lagrangeInterpolationAtZero(points.subList(0, k));
        System.out.println("Secret (constant c) = " + secret);
    }

    public static BigInteger lagrangeInterpolationAtZero(List<BigInteger[]> points) {
        BigInteger result = BigInteger.ZERO;
        int k = points.size();

        for (int i = 0; i < k; i++) {
            BigInteger xi = points.get(i)[0];
            BigInteger yi = points.get(i)[1];

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger xj = points.get(j)[0];

                    numerator = numerator.multiply(xj.negate()).mod(PRIME); // (0 - xj)
                    denominator = denominator.multiply(xi.subtract(xj)).mod(PRIME); // (xi - xj)
                }
            }

            BigInteger denomInv = denominator.modInverse(PRIME); // inverse of denominator mod PRIME
            BigInteger term = yi.multiply(numerator).mod(PRIME).multiply(denomInv).mod(PRIME);
            result = result.add(term).mod(PRIME);
        }

        return result;
    }
}
