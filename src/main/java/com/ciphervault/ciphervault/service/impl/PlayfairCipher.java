package com.ciphervault.ciphervault.service.impl;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class PlayfairCipher {

    // Spring Boot calls this method from CipherService.java
    public String process(String text, String key, boolean encrypt) {
        if (clean(text).isEmpty()) {
            throw new IllegalArgumentException(
                encrypt ? "Plaintext must contain at least one letter." : "Ciphertext must contain letters."
            );
        }

        PlayfairEngine pf = new PlayfairEngine(key == null ? "" : key);
        pf.generateCipherKey();

        if (encrypt) {
            pf.plainText = text;
            pf.formatPlainText();
            return pf.encryptMessage();
        } else {
            return pf.decryptMessage(text);
        }
    }

    private String clean(String text) {
        throw new UnsupportedOperationException("Unimplemented method 'clean'");
    }
}

class PlayfairEngine {

    String key;
    String plainText;
    char[][] matrix = new char[5][5];

    static final String ALPHABET = "ABCDEFGHIKLMNOPQRSTUVWXYZ";

    PlayfairEngine(String key) {
        this.key = key;
    }

    // Common Cleaning Method
    static String clean(String s) {
        if (s == null) return "";
        return s.replaceAll("[^a-zA-Z]", "")
                .toUpperCase()
                .replace('J', 'I');
    }

    // Clean Playfair Key
    String cleanPlayFairKey() {
        String cleanedKey = clean(key);
        LinkedHashSet<Character> uniqueChars = new LinkedHashSet<>();

        for (char ch : cleanedKey.toCharArray()) {
            uniqueChars.add(ch);
        }

        StringBuilder result = new StringBuilder();
        for (char ch : uniqueChars) {
            result.append(ch);
        }

        return result.toString();
    }

    // Generate 5x5 Cipher Matrix
    void generateCipherKey() {
        String cleanedKey = cleanPlayFairKey();
        StringBuilder cipherKey = new StringBuilder(cleanedKey);

        for (char ch : ALPHABET.toCharArray()) {
            if (cipherKey.indexOf(String.valueOf(ch)) == -1) {
                cipherKey.append(ch);
            }
        }

        int index = 0;
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                matrix[row][col] = cipherKey.charAt(index);
                index++;
            }
        }
    }

    // Get Filler Character
    char getFiller(char ch) {
        return ch == 'Z' ? 'X' : 'Z';
    }

    // Format Plain Text into Digraphs
    void formatPlainText() {
        String cleanedText = clean(plainText);
        StringBuilder formattedText = new StringBuilder();

        int i = 0;
        while (i < cleanedText.length()) {
            char first = cleanedText.charAt(i);

            if (i + 1 < cleanedText.length()) {
                char second = cleanedText.charAt(i + 1);

                if (first == second) {
                    formattedText.append(first);
                    formattedText.append(getFiller(first));
                    i++;
                } else {
                    formattedText.append(first);
                    formattedText.append(second);
                    i += 2;
                }
            } else {
                formattedText.append(first);
                formattedText.append(getFiller(first));
                i++;
            }
        }

        plainText = formattedText.toString();
    }

    // Form Pairs
    ArrayList<String> formPairs() {
        ArrayList<String> pairs = new ArrayList<>();

        for (int i = 0; i < plainText.length(); i += 2) {
            pairs.add(plainText.substring(i, i + 2));
        }

        return pairs;
    }

    // Find Character Position
    int[] getCharPos(char ch) {
        int[] position = {0, 0};

        if (ch == 'J') {
            ch = 'I';
        }

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                if (matrix[row][col] == ch) {
                    position[0] = row;
                    position[1] = col;
                    return position;
                }
            }
        }

        return position;
    }

    // Common Process Method
    String process(String text, int shift) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < text.length(); i += 2) {
            char first = text.charAt(i);
            char second = text.charAt(i + 1);

            int[] pos1 = getCharPos(first);
            int[] pos2 = getCharPos(second);

            int row1 = pos1[0];
            int col1 = pos1[1];
            int row2 = pos2[0];
            int col2 = pos2[1];

            // Same Row
            if (row1 == row2) {
                result.append(matrix[row1][(col1 + shift) % 5]);
                result.append(matrix[row2][(col2 + shift) % 5]);
            }
            // Same Column
            else if (col1 == col2) {
                result.append(matrix[(row1 + shift) % 5][col1]);
                result.append(matrix[(row2 + shift) % 5][col2]);
            }
            // Rectangle Rule
            else {
                result.append(matrix[row1][col2]);
                result.append(matrix[row2][col1]);
            }
        }

        return result.toString();
    }

    // Encrypt Message
    String encryptMessage() {
        return process(plainText, 1);
    }

    // Decrypt Message
    String decryptMessage(String cipherText) {
        cipherText = clean(cipherText);

        if (cipherText.length() % 2 != 0) {
            throw new IllegalArgumentException(
                "Ciphertext must have an even number of characters."
            );
        }

        return process(cipherText, 4);
    }
}