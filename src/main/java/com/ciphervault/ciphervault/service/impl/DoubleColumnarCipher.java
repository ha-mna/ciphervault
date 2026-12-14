package com.ciphervault.ciphervault.service.impl;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.Comparator;

@Component
public class DoubleColumnarCipher {

    public String process(String text, String key1, String key2, boolean encrypt) {
        validateKey(key1, "Primary");
        String secondKey = (key2 == null || key2.isBlank()) ? key1 : key2;
        validateKey(secondKey, "Secondary");

        if (encrypt) {
            String pass1 = singleColumnarEncrypt(text, key1.trim());
            return singleColumnarEncrypt(pass1, secondKey.trim());
        } else {
            String pass1 = singleColumnarDecrypt(text, secondKey.trim());
            return singleColumnarDecrypt(pass1, key1.trim());
        }
    }

    private void validateKey(String key, String label) {
        if (key == null || key.trim().length() < 2 || !key.trim().chars().allMatch(Character::isLetter)) {
            throw new IllegalArgumentException(label + " Double Columnar keyword must be at least 2 alphabetic letters.");
        }
    }

    private Integer[] getColumnOrder(String key) {
        String upper = key.toUpperCase();
        Integer[] order = new Integer[upper.length()];
        for (int i = 0; i < order.length; i++) order[i] = i;

        Arrays.sort(order, Comparator.comparingInt((Integer i) -> upper.charAt(i)).thenComparingInt(i -> i));
        return order;
    }

    private String singleColumnarEncrypt(String text, String key) {
        int cols = key.length();
        int rows = (int) Math.ceil((double) text.length() / cols);
        Integer[] order = getColumnOrder(key);

        StringBuilder result = new StringBuilder();
        for (int col : order) {
            for (int r = 0; r < rows; r++) {
                int idx = r * cols + col;
                if (idx < text.length()) {
                    result.append(text.charAt(idx));
                }
            }
        }
        return result.toString();
    }

    private String singleColumnarDecrypt(String cipher, String key) {
        int cols = key.length();
        int len = cipher.length();
        int fullRows = len / cols;
        int extraCols = len % cols;
        Integer[] order = getColumnOrder(key);

        char[][] grid = new char[fullRows + (extraCols > 0 ? 1 : 0)][cols];
        int idx = 0;

        for (int col : order) {
            int colHeight = fullRows + (col < extraCols ? 1 : 0);
            for (int r = 0; r < colHeight; r++) {
                grid[r][col] = cipher.charAt(idx++);
            }
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < len; i++) {
            result.append(grid[i / cols][i % cols]);
        }
        return result.toString();
    }
}