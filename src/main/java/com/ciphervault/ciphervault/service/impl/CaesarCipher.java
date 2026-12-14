package com.ciphervault.ciphervault.service.impl;

import org.springframework.stereotype.Component;

@Component
public class CaesarCipher {

    public String process(String text, String keyStr, boolean encrypt) {
        int shift;
        try {
            shift = Integer.parseInt(keyStr.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Caesar key must be a valid integer shift (e.g., 3).");
        }

        int effectiveShift = ((shift % 26) + 26) % 26;
        if (!encrypt) {
            effectiveShift = (26 - effectiveShift) % 26;
        }

        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isUpperCase(c)) {
                result.append((char) ('A' + (c - 'A' + effectiveShift) % 26));
            } else if (Character.isLowerCase(c)) {
                result.append((char) ('a' + (c - 'a' + effectiveShift) % 26));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
} 