package com.ciphervault.ciphervault.dto;

public record CipherRequest(
    String cipher,    // CAESAR, VIGENERE, PLAYFAIR, ATBASH, HILL, RAIL_FENCE, DOUBLE_COLUMNAR
    String mode,      // ENCRYPT or DECRYPT
    String text,
    String key,       // Primary key (shift, keyword, rails, or comma-separated matrix)
    String secondaryKey // Optional second keyword for Double Columnar (if omitted, reuses primary key)
) {}