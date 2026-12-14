package com.ciphervault.ciphervault.service.impl;

import org.springframework.stereotype.Component;

@Component
public class RailFenceCipher {

    public String process(String text, String keyStr, boolean encrypt) {
        int rails;
        try {
            rails = Integer.parseInt(keyStr.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Rail Fence key must be an integer >= 2.");
        }
        if (rails < 2) {
            throw new IllegalArgumentException("Rail Fence key must be at least 2.");
        }
        if (text.length() <= 1 || rails >= text.length()) {
            return text;
        }

        return encrypt ? encrypt(text, rails) : decrypt(text, rails);
    }

    private String encrypt(String text, int rails) {
        StringBuilder[] fence = new StringBuilder[rails];
        for (int i = 0; i < rails; i++) fence[i] = new StringBuilder();

        int rail = 0, dir = 1;
        for (char c : text.toCharArray()) {
            fence[rail].append(c);
            rail += dir;
            if (rail == 0 || rail == rails - 1) dir = -dir;
        }

        StringBuilder result = new StringBuilder();
        for (StringBuilder sb : fence) result.append(sb);
        return result.toString();
    }

    private String decrypt(String cipher, int rails) {
        int len = cipher.length();
        int[] railCounts = new int[rails];
        int rail = 0, dir = 1;

        for (int i = 0; i < len; i++) {
            railCounts[rail]++;
            rail += dir;
            if (rail == 0 || rail == rails - 1) dir = -dir;
        }

        char[][] fence = new char[rails][];
        int idx = 0;
        for (int r = 0; r < rails; r++) {
            fence[r] = cipher.substring(idx, idx + railCounts[r]).toCharArray();
            idx += railCounts[r];
        }

        int[] pointers = new int[rails];
        StringBuilder result = new StringBuilder();
        rail = 0;
        dir = 1;
        for (int i = 0; i < len; i++) {
            result.append(fence[rail][pointers[rail]++]);
            rail += dir;
            if (rail == 0 || rail == rails - 1) dir = -dir;
        }
        return result.toString();
    }
}