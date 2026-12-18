package com.ciphervault.ciphervault.service.impl;
import org.springframework.stereotype.Component;

@Component
public class AdvanceHillCipher {

    public String process(String text, String keyStr, boolean encrypt) {
        int[][] matrix = parseAndValidateMatrix(keyStr);
        int n = matrix.length;

        if (!encrypt) {
            matrix = invertMatrixMod26(matrix);
        }

        String clean = text.toUpperCase().replaceAll("[^A-Z]", "");
        if (clean.isEmpty()) return "";

        // Pad with 'X' to match matrix dimension n
        StringBuilder padded = new StringBuilder(clean);
        while (padded.length() % n != 0) {
            padded.append('X');
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < padded.length(); i += n) {
            int[] vec = new int[n];
            for (int j = 0; j < n; j++) {
                vec[j] = padded.charAt(i + j) - 'A';
            }

            for (int r = 0; r < n; r++) {
                int sum = 0;
                for (int c = 0; c < n; c++) {
                    sum += matrix[r][c] * vec[c];
                }
                result.append((char) ('A' + mod26(sum)));
            }
        }
        return result.toString();
    }

    private int[][] parseAndValidateMatrix(String keyStr) {
        if (keyStr == null || keyStr.isBlank()) {
            throw new IllegalArgumentException("Hill cipher key is required (4 numbers for 2x2 or 9 for 3x3).");
        }
        String[] parts = keyStr.trim().split("[,\\s]+");
        int n;
        if (parts.length == 4) n = 2;
        else if (parts.length == 9) n = 3;
        else {
            throw new IllegalArgumentException("Hill matrix key must contain exactly 4 integers (2x2) or 9 integers (3x3).");
        }

        int[][] matrix = new int[n][n];
        try {
            for (int i = 0; i < parts.length; i++) {
                matrix[i / n][i % n] = mod26(Integer.parseInt(parts[i]));
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Hill matrix key must contain only integers.");
        }

        int det = determinantMod26(matrix);
        if (gcd(det, 26) != 1) {
            throw new IllegalArgumentException(
                "Invalid Hill key: Matrix is not invertible modulo 26 (det = " + det + ", shares factor with 26)."
            );
        }
        return matrix;
    }

    private int determinantMod26(int[][] m) {
        if (m.length == 2) {
            return mod26(m[0][0] * m[1][1] - m[0][1] * m[1][0]);
        }
        int det = m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1])
                - m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0])
                + m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]);
        return mod26(det);
    }

    private int[][] invertMatrixMod26(int[][] m) {
        int det = determinantMod26(m);
        int detInv = modInverse(det, 26);
        int n = m.length;
        int[][] inv = new int[n][n];

        if (n == 2) {
            inv[0][0] = mod26(m[1][1] * detInv);
            inv[0][1] = mod26(-m[0][1] * detInv);
            inv[1][0] = mod26(-m[1][0] * detInv);
            inv[1][1] = mod26(m[0][0] * detInv);
        } else {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    int cofactor = getCofactor3x3(m, r, c);
                    inv[c][r] = mod26(cofactor * detInv); // Transposed cofactor (adjugate) * detInv
                }
            }
        }
        return inv;
    }

    private int getCofactor3x3(int[][] m, int row, int col) {
        int[] sub = new int[4];
        int idx = 0;
        for (int r = 0; r < 3; r++) {
            if (r == row) continue;
            for (int c = 0; c < 3; c++) {
                if (c == col) continue;
                sub[idx++] = m[r][c];
            }
        }
        int minor = sub[0] * sub[3] - sub[1] * sub[2];
        return ((row + col) % 2 == 0) ? minor : -minor;
    }

    private int mod26(int x) {
        return ((x % 26) + 26) % 26;
    }

    private int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    private int modInverse(int a, int m) {
        for (int x = 1; x < m; x++) {
            if ((a * x) % m == 1) return x;
        }
        throw new IllegalArgumentException("Modular inverse does not exist.");
    }
}