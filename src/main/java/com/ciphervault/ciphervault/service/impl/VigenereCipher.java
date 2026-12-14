package com.ciphervault.ciphervault.service.impl;

import org.springframework.stereotype.Component;

@Component
public class VigenereCipher {

    public String process(String text, String key, boolean encrypt) {
        if (key == null || key.isBlank() || !key.chars().allMatch(Character::isLetter)) {
            throw new IllegalArgumentException("Vigenère key must contain only alphabetic characters (A-Z).");
        }

        String normalizedKey = key.toUpperCase();
        StringBuilder result = new StringBuilder();
        int keyIndex = 0;

        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                int shift = normalizedKey.charAt(keyIndex % normalizedKey.length()) - 'A';
                if (!encrypt) {
                    shift = (26 - shift) % 26;
                }
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                result.append((char) (base + (c - base + shift) % 26));
                keyIndex++;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}