package com.ciphervault.ciphervault.service.impl;

import org.springframework.stereotype.Component;
import java.util.HashMap;

@Component
public class AtbashCipher {

    // Map to lookup various alphabets
    static HashMap<Character, Character> lookup_table = new HashMap<Character, Character>() {{
        put('A', 'Z'); put('B', 'Y'); put('C', 'X'); put('D', 'W'); put('E', 'V'); put('F', 'U');
        put('G', 'T'); put('H', 'S'); put('I', 'R'); put('J', 'Q'); put('K', 'P'); put('L', 'O');
        put('M', 'N'); put('N', 'M'); put('O', 'L'); put('P', 'K'); put('Q', 'J'); put('R', 'I');
        put('S', 'H'); put('T', 'G'); put('U', 'F'); put('V', 'E'); put('W', 'D'); put('X', 'C');
        put('Y', 'B'); put('Z', 'A');
    }};

    // Spring Boot calls this method from CipherService.java
    public String process(String text, String key, boolean encrypt) {
        return atbash(text);
    }

    // Your Atbash Cipher function (handles both encrypt & decrypt)
    public static String atbash(String message) {
        String cipher = "";
        for (char letter : message.toCharArray()) {
            if (lookup_table.containsKey(Character.toUpperCase(letter))) {
                char converted = lookup_table.get(Character.toUpperCase(letter));
                cipher += Character.isLowerCase(letter) ? Character.toLowerCase(converted) : converted;
            } else {
                cipher += letter;
            }
        }
        return cipher;
    }
}