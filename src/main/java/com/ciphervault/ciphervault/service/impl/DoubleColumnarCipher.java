package com.ciphervault.ciphervault.service.impl;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class DoubleColumnarCipher {

    // Padding character: '\0' won't collide with letters, numbers, punctuation, or '_'
    private static final char PAD = '\0';

    // Spring Boot calls this method from CipherService.java
    public String process(String text, String key1, String key2, boolean encrypt) {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("Text cannot be empty.");
        }
        if (key1 == null || key1.trim().length() < 2) {
            throw new IllegalArgumentException("Primary keyword must be at least 2 characters long.");
        }

        String primary = key1.trim();
        // If secondary key is left blank on the website, default to primary key
        String secondary = (key2 == null || key2.trim().isEmpty()) ? primary : key2.trim();

        if (encrypt) {
            return doubleEncrypt(text, primary, secondary);
        } else {
            return doubleDecrypt(text, primary, secondary);
        }
    }

    // Returns column indices sorted alphabetically by key character.
    // Ties (duplicate letters) preserve their original left-to-right order.
    static int[] getSortedColumnOrder(String key) {
        Integer[] order = new Integer[key.length()];
        for (int i = 0; i < key.length(); i++) {
            order[i] = i;
        }
        Arrays.sort(order, (a, b) -> {
            int cmp = Character.compare(
                Character.toUpperCase(key.charAt(a)),
                Character.toUpperCase(key.charAt(b))
            );
            return cmp != 0 ? cmp : Integer.compare(a, b);
        });

        int[] result = new int[order.length];
        for (int i = 0; i < order.length; i++) {
            result[i] = order[i];
        }
        return result;
    }

    // Single Columnar Encryption (supports all characters & duplicate key letters)
    static String encryptSingle(String msg, String key) {
        int col = key.length();
        int row = (int) Math.ceil((double) msg.length() / col);
        char[][] matrix = new char[row][col];

        for (int i = 0, k = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                matrix[i][j] = (k < msg.length()) ? msg.charAt(k++) : PAD;
            }
        }

        int[] colOrder = getSortedColumnOrder(key);
        StringBuilder cipher = new StringBuilder(row * col);
        for (int columnIndex : colOrder) {
            for (int i = 0; i < row; i++) {
                cipher.append(matrix[i][columnIndex]);
            }
        }
        return cipher.toString();
    }

    // Single Columnar Decryption (safe against trailing padding mismatch)
    static String decryptSingle(String cipher, String key) {
        int col = key.length();
        int row = (int) Math.ceil((double) cipher.length() / col);
        char[][] cipherMat = new char[row][col];

        // Fill matrix column-wise safely
        int k = 0;
        for (int j = 0; j < col; j++) {
            for (int i = 0; i < row; i++) {
                cipherMat[i][j] = (k < cipher.length()) ? cipher.charAt(k++) : PAD;
            }
        }

        // Map each original column back to its position in the sorted ciphertext
        int[] colOrder = getSortedColumnOrder(key);
        int[] inverseOrder = new int[col];
        for (int sortedPos = 0; sortedPos < col; sortedPos++) {
            inverseOrder[colOrder[sortedPos]] = sortedPos;
        }

        char[][] decCipher = new char[row][col];
        for (int origCol = 0; origCol < col; origCol++) {
            int sortedCol = inverseOrder[origCol];
            for (int i = 0; i < row; i++) {
                decCipher[i][origCol] = cipherMat[i][sortedCol];
            }
        }

        StringBuilder msg = new StringBuilder(row * col);
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                msg.append(decCipher[i][j]);
            }
        }
        return msg.toString();
    }

    // Double Encryption: Key 1 -> Key 2
    static String doubleEncrypt(String msg, String key1, String key2) {
        String firstPass = encryptSingle(msg, key1);
        return encryptSingle(firstPass, key2);
    }

    // Double Decryption: Key 2 -> Key 1, removing extra padding between passes
    static String doubleDecrypt(String cipher, String key1, String key2) {
        String firstPass = decryptSingle(cipher, key2);

        // Trim extra padding added by key2 so firstPass length matches key1's exact grid
        int len1 = key1.length();
        int trimmedLen = (firstPass.length() / len1) * len1;
        while (firstPass.length() > trimmedLen && firstPass.endsWith(String.valueOf(PAD))) {
            firstPass = firstPass.substring(0, firstPass.length() - 1);
        }

        String decrypted = decryptSingle(firstPass, key1);
        return decrypted.replace(String.valueOf(PAD), "");
    }
}