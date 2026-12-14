package com.ciphervault.ciphervault.service.impl;

import org.springframework.stereotype.Component;
import java.util.LinkedHashSet;
import java.util.Set;

@Component
public class PlayfairCipher {

    public String process(String text, String key, boolean encrypt) {
        if (key == null || key.isBlank() || !key.chars().allMatch(Character::isLetter)) {
            throw new IllegalArgumentException("Playfair key must contain only alphabetic characters.");
        }

        char[][] grid = buildGrid(key);
        String prepared = prepareText(text, encrypt);
        StringBuilder result = new StringBuilder();
        int dir = encrypt ? 1 : 4; // +1 mod 5 for encrypt, -1 (+4) mod 5 for decrypt

        for (int i = 0; i < prepared.length(); i += 2) {
            char a = prepared.charAt(i);
            char b = prepared.charAt(i + 1);
            int[] posA = findPos(grid, a);
            int[] posB = findPos(grid, b);

            if (posA[0] == posB[0]) { // Same row
                result.append(grid[posA[0]][(posA[1] + dir) % 5]);
                result.append(grid[posB[0]][(posB[1] + dir) % 5]);
            } else if (posA[1] == posB[1]) { // Same column
                result.append(grid[(posA[0] + dir) % 5][posA[1]]);
                result.append(grid[(posB[0] + dir) % 5][posB[1]]);
            } else { // Rectangle
                result.append(grid[posA[0]][posB[1]]);
                result.append(grid[posB[0]][posA[1]]);
            }
        }
        return result.toString();
    }

    private char[][] buildGrid(String key) {
        Set<Character> used = new LinkedHashSet<>();
        String combined = (key + "ABCDEFGHIKLMNOPQRSTUVWXYZ").toUpperCase().replace('J', 'I');
        for (char c : combined.toCharArray()) {
            if (c >= 'A' && c <= 'Z') {
                used.add(c);
            }
        }
        char[][] grid = new char[5][5];
        int idx = 0;
        for (char c : used) {
            grid[idx / 5][idx % 5] = c;
            idx++;
        }
        return grid;
    }

    private String prepareText(String text, boolean encrypt) {
        String clean = text.toUpperCase().replaceAll("[^A-Z]", "").replace('J', 'I');
        if (!encrypt) {
            if (clean.length() % 2 != 0) {
                throw new IllegalArgumentException("Playfair ciphertext must have an even number of letters.");
            }
            return clean;
        }

        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < clean.length()) {
            char first = clean.charAt(i);
            sb.append(first);
            if (i + 1 < clean.length()) {
                char second = clean.charAt(i + 1);
                if (first == second) {
                    sb.append(first == 'X' ? 'Q' : 'X');
                    i++;
                } else {
                    sb.append(second);
                    i += 2;
                }
            } else {
                sb.append(first == 'X' ? 'Q' : 'X');
                i++;
            }
        }
        return sb.toString();
    }

    private int[] findPos(char[][] grid, char target) {
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                if (grid[r][c] == target) return new int[]{r, c};
            }
        }
        throw new IllegalStateException("Character not found in Playfair grid: " + target);
    }
}