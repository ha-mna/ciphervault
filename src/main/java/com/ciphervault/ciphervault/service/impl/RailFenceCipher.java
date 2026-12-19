package com.ciphervault.ciphervault.service.impl;

import org.springframework.stereotype.Component;
import java.util.Arrays;

@Component
public class RailFenceCipher {

    // Spring Boot calls this method from CipherService.java
    public String process(String text, String keyStr, boolean encrypt) {
        int key;
        try {
            key = Integer.parseInt(keyStr.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Key must be a valid integer greater than 0");
        }

        if (encrypt) {
            return encryptRailFence(text, key);
        } else {
            return decryptRailFence(text, key);
        }
    }

    private static void validateInput(String text, int key) {
        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null");
        }
        if (key <= 0) {
            throw new IllegalArgumentException("Key must be greater than 0");
        }
    }

    public static String encryptRailFence(String text, int key) {
        validateInput(text, key);

        if (key == 1 || text.isEmpty()) {
            return text;
        }

        char[][] rail = new char[key][text.length()];

        for (int i = 0; i < key; i++) {
            Arrays.fill(rail[i], '\n');
        }

        boolean dirDown = false;
        int row = 0, col = 0;

        for (int i = 0; i < text.length(); i++) {
            if (row == 0 || row == key - 1) {
                dirDown = !dirDown;
            }

            rail[row][col++] = text.charAt(i);

            if (dirDown) {
                row++;
            } else {
                row--;
            }
        }

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < key; i++) {
            for (int j = 0; j < text.length(); j++) {
                if (rail[i][j] != '\n') {
                    result.append(rail[i][j]);
                }
            }
        }

        return result.toString();
    }

    public static String decryptRailFence(String cipher, int key) {
        validateInput(cipher, key);

        if (key == 1 || cipher.isEmpty()) {
            return cipher;
        }

        char[][] rail = new char[key][cipher.length()];

        for (int i = 0; i < key; i++) {
            Arrays.fill(rail[i], '\n');
        }

        boolean dirDown = true;
        int row = 0, col = 0;
        final char marker = '\0';

        for (int i = 0; i < cipher.length(); i++) {
            if (row == 0) {
                dirDown = true;
            }

            if (row == key - 1) {
                dirDown = false;
            }

            rail[row][col++] = marker;

            if (dirDown) {
                row++;
            } else {
                row--;
            }
        }

        int index = 0;

        for (int i = 0; i < key; i++) {
            for (int j = 0; j < cipher.length(); j++) {
                if (rail[i][j] == marker && index < cipher.length()) {
                    rail[i][j] = cipher.charAt(index++);
                }
            }
        }

        StringBuilder result = new StringBuilder();

        row = 0;
        col = 0;

        for (int i = 0; i < cipher.length(); i++) {
            if (row == 0) {
                dirDown = true;
            }

            if (row == key - 1) {
                dirDown = false;
            }

            if (rail[row][col] != marker) {
                result.append(rail[row][col++]);
            }

            if (dirDown) {
                row++;
            } else {
                row--;
            }
        }

        return result.toString();
    }
}