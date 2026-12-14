package com.ciphervault.ciphervault.dto;

public record CipherResponse(
    boolean success,
    String result,
    String errorMessage
) {
    public static CipherResponse ok(String result) {
        return new CipherResponse(true, result, null);
    }

    public static CipherResponse error(String message) {
        return new CipherResponse(false, null, message);
    }
}