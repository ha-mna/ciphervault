package com.ciphervault.ciphervault.service.impl;

import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class AdvanceHillCipher {

    // Spring Boot calls this method from CipherService.java
    public String process(String text, String key, boolean encrypt) {
        if (encrypt) {
            return encrypt(text, key);
        } else {
            return decrypt(text, key);
        }
    }

    public static int[] pad(byte[] data) {
        int l = data.length;
        int padLen = 4 - (l % 4);
        int[] result = new int[data.length + padLen];

        for (int i = 0; i < data.length; i++) {         // byte to 0..255
            result[i] = data[i] & 0xFF;
        }
        for (int i = data.length; i < result.length; i++) {         // filling the end with padLen
            result[i] = padLen;
        }
        return result;
    }

    public static byte[] unpad(int[] data) {
        int p = data[data.length - 1];
        if (p < 1 || p > 4) {       // checking the range
            throw new IllegalArgumentException("Wrong key or corrupted ciphertext");
        }
        for (int i = data.length - p; i < data.length; i++) {   // last p values must all equal p
            if (data[i] != p) {
                throw new IllegalArgumentException("Wrong key or corrupted ciphertext");
            }
        }
        byte[] result = new byte[data.length - p];     // keep everything except the padding
        for (int i = 0; i < data.length - p; i++) {
            result[i] = (byte) data[i];
        }
        return result;
    }

    public static int[] processBlocks(int[] data, int[][] a) {
        int[] output = new int[data.length];

        for (int i = 0; i < data.length; i += 4) {          // 4 numbers at a time
            int[] block = new int[4];
            for (int j = 0; j < 4; j++) {
                block[j] = data[i + j];                     // copy the block
            }
            int[] result = MatrixUtils.multiplyVector(a, block);   // A × block (mod 256)

            for (int j = 0; j < 4; j++) {
                output[i + j] = result[j];                  // copy result into output
            }
        }
        return output;
    }

    public static String encrypt(String plaintext, String key) {
        int[][] a = KeyGenerator.buildKey(key);
        byte[] bytes = plaintext.getBytes(StandardCharsets.UTF_8);
        int[] padded = pad(bytes);
        int[] encrypted = processBlocks(padded, a);
        byte[] out = new byte[encrypted.length];

        for (int i = 0; i < encrypted.length; i++) {
            out[i] = (byte) encrypted[i];
        }

        return Base64.getEncoder().encodeToString(out);                  // 7. Base64 text
    }

    public static String decrypt(String ciphertext, String key) {
        int[][] a = KeyGenerator.buildKey(key);
        byte[] bytes;

        try {
            bytes = Base64.getDecoder().decode(ciphertext);               // Base64 to bytes
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ciphertext is not valid Base64");
        }

        if (bytes.length == 0 || bytes.length % 4 != 0) {
            throw new IllegalArgumentException("Ciphertext length is invalid");
        }

        int[] data = new int[bytes.length];                               // bytes to 0..255
        for (int i = 0; i < bytes.length; i++) {
            data[i] = bytes[i] & 0xFF;
        }

        int[] decrypted = processBlocks(data, a);
        byte[] original = unpad(decrypted);
        return new String(original, StandardCharsets.UTF_8);
    }
}

class KeyGenerator {
    public static int[][] join(int[][] a11, int[][] a12, int[][] a21, int[][] a22) {
        int n = a11.length;
        int[][] result = new int[2 * n][2 * n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                result[i][j]         = a11[i][j];   // top-left
                result[i][j + n]     = a12[i][j];   // top-right
                result[i + n][j]     = a21[i][j];   // bottom-left
                result[i + n][j + n] = a22[i][j];   // bottom-right
            }
        }
        return result;
    }

    public static int[][] buildKey(String password) {
        if (password == null || password.length() != 5) {
            throw new IllegalArgumentException("INVALID PASSWORD, password must be 5 characters long");
        }
        byte[] ascii = password.getBytes(StandardCharsets.UTF_8);

        for (int i = 0; i < ascii.length; i++) {        // for characters like é or €
            if (ascii[i] < 0) {
                throw new IllegalArgumentException("Password must contain only ASCII characters");
            }
        }
        int k = ascii[4];
        if (k % 2 == 0) {      // if k is even, make it odd
            k = k + 1;
        }
        if (k == 1) {         // k is weak
            k = 3;
        }
        int invK = MatrixUtils.modInverse(k);
        int[][] a11 = new int[2][2];
        int m = -1;
        for (int i = 0; i < 2; i++) {         // conversion of 1D byte array to 2D A11 array
            for (int j = 0; j < 2; j++) {
                m++;
                a11[i][j] = ascii[m];
            }
        }
        int[][] id = MatrixUtils.identity(2);
        int[][] a12 = MatrixUtils.scale(MatrixUtils.sub2D(id, a11), k);
        int[][] a21 = MatrixUtils.scale(MatrixUtils.add2D(id, a11), invK);
        int[][] a22 = MatrixUtils.scale(a11, -1);

        int[][] a = KeyGenerator.join(a11, a12, a21, a22);

        if (!MatrixUtils.isIdentity(MatrixUtils.multiply(a, a))) {
            throw new IllegalArgumentException("Key is not involutory");
        }
        return a;
    }
}

class MatrixUtils {
    static int M = 256;

    public static int mod(int a) {      // taking a mod
        int num = ((a % M) + M) % M;
        return num;
    }

    public static int modInverse(int k) {    // inverse of a key
        if (k % 2 == 0) {
            throw new IllegalArgumentException("Key cannot be a even number");
        } else {
            for (int i = 1; i <= 255; i = i + 2) {
                int inverseK = k * i;
                inverseK = MatrixUtils.mod(inverseK);
                if (inverseK == 1) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static int[][] multiply(int[][] a, int[][] b) {      // multiply 2 matrices
        int col_length = a[0].length;
        int row_length = b.length;
        int[][] result = new int[a.length][b[0].length];
        if (col_length != row_length) {
            throw new IllegalArgumentException("As order of both matrices is not valid for multipication, so multipication not possible.");
        } else {
            for (int i = 0; i < a.length; i++) {
                for (int j = 0; j < b[0].length; j++) {
                    for (int k = 0; k < a[0].length; k++) {
                        result[i][j] += a[i][k] * b[k][j];
                        result[i][j] = mod(result[i][j]);
                    }
                }
            }
        }
        return result;
    }

    public static int[] multiplyVector(int[][] a, int[] v) {      // for encryption, C = A × P
        int col_length = a[0].length;
        int row_length = v.length;
        int[] result = new int[row_length];
        if (row_length != col_length) {
            throw new IllegalArgumentException("As order of both matrices is not valid for multipication, so multipication not possible.");
        } else {
            for (int i = 0; i < a.length; i++) {
                for (int j = 0; j < v.length; j++) {
                    result[i] += a[i][j] * v[j];
                }
            }
        }
        for (int i = 0; i < result.length; i++) {
            result[i] = mod(result[i]);
        }
        return result;
    }

    public static int[][] add2D(int[][] a, int[][] b) {      // adding 2d matrices of same size
        int[][] result = new int[a.length][b[0].length];
        if (a.length != b.length || a[0].length != b[0].length) {
            throw new IllegalArgumentException("As order of both matrices does not match so addition is not possoble");
        } else {
            for (int i = 0; i < a.length; i++) {
                for (int j = 0; j < a[0].length; j++) {
                    result[i][j] = a[i][j] + b[i][j];
                    result[i][j] = mod(result[i][j]);
                }
            }
        }
        return result;
    }

    public static int[][] sub2D(int[][] a, int[][] b) {      // substracting 2d matrices of same size
        int[][] result = new int[a.length][b[0].length];
        if (a.length != b.length || a[0].length != b[0].length) {
            throw new IllegalArgumentException("As order of both matrices does not match so addition is not possoble");
        } else {
            for (int i = 0; i < a.length; i++) {
                for (int j = 0; j < a[0].length; j++) {
                    result[i][j] = a[i][j] - b[i][j];
                    result[i][j] = mod(result[i][j]);
                }
            }
        }
        return result;
    }

    public static int[][] scale(int[][] a, int s) {
        int[][] result = new int[a.length][a[0].length];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[0].length; j++) {
                result[i][j] = a[i][j] * s;
                result[i][j] = mod(result[i][j]);
            }
        }
        return result;
    }

    public static boolean isIdentity(int[][] a) {
        if (a.length != a[0].length) {
            return false;
        } else {
            boolean valid = false;
            for (int i = 0; i < a.length; i++) {
                for (int j = 0; j < a.length; j++) {
                    valid = false;
                    if (i == j) {
                        if (a[i][j] == 1) {
                            valid = true;
                        }
                    } else {
                        if (a[i][j] == 0) {
                            valid = true;
                        }
                    }
                    if (valid == false) {
                        return false;
                    }
                }
            }
            return true;
        }
    }

    public static int[][] identity(int n) {
        int[][] result = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    result[i][j] = 1;
                } else {
                    result[i][j] = 0;
                }
            }
        }
        return result;
    }
}