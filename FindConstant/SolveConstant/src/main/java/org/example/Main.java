package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.math.BigInteger;
import java.util.*;

public class Main {

    static class Point {
        BigInteger x, y;
        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File("input.json"));

        int k = root.get("keys").get("k").asInt();

        List<Point> points = new ArrayList<>();
        Iterator<Map.Entry<String, JsonNode>> fields = root.fields();

        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();

            if (entry.getKey().equals("keys")) continue;

            BigInteger x = new BigInteger(entry.getKey());

            int base = Integer.parseInt(entry.getValue().get("base").asText());
            String value = entry.getValue().get("value").asText();

            BigInteger y = new BigInteger(value, base);

            points.add(new Point(x, y));
        }

        // sort by x
        points.sort(Comparator.comparing(p -> p.x));

        // take first k points
        points = points.subList(0, k);


        BigInteger constant = lagrangeAtZero(points);
        System.out.println("\nConstant C = " + constant);
    }

    // Correct & simple Lagrange at x = 0
    private static BigInteger lagrangeAtZero(List<Point> pts) {

        BigInteger resultNum = BigInteger.ZERO;
        BigInteger resultDen = BigInteger.ONE;

        int k = pts.size();

        for (int i = 0; i < k; i++) {

            BigInteger num = pts.get(i).y;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;

                num = num.multiply(pts.get(j).x.negate());
                den = den.multiply(pts.get(i).x.subtract(pts.get(j).x));
            }

            // add num/den to resultNum/resultDen
            resultNum = resultNum.multiply(den).add(num.multiply(resultDen));
            resultDen = resultDen.multiply(den);

            // reduce fraction
            BigInteger gcd = resultNum.gcd(resultDen);
            resultNum = resultNum.divide(gcd);
            resultDen = resultDen.divide(gcd);
        }

        return resultNum.divide(resultDen);
    }
}