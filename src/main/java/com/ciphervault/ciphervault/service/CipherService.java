package com.ciphervault.ciphervault.service;

import com.ciphervault.ciphervault.dto.CipherRequest;
import com.ciphervault.ciphervault.service.impl.*;
import org.springframework.stereotype.Service;

@Service
public class CipherService {

    private final Rot13 caesar;
    private final VigenereCipher vigenere;
    private final PlayfairCipher playfair;
    private final AtbashCipher atbash;
    private final AdvanceHillCipher hill;
    private final RailFenceCipher railFence;
    private final DoubleColumnarCipher doubleColumnar;

    public CipherService(
            Rot13 caesar,
            VigenereCipher vigenere,
            PlayfairCipher playfair,
            AtbashCipher atbash,
            AdvanceHillCipher hill,
            RailFenceCipher railFence,
            DoubleColumnarCipher doubleColumnar) {
        this.caesar = caesar;
        this.vigenere = vigenere;
        this.playfair = playfair;
        this.atbash = atbash;
        this.hill = hill;
        this.railFence = railFence;
        this.doubleColumnar = doubleColumnar;
    }

    public String execute(CipherRequest req) {
        if (req.text() == null) {
            throw new IllegalArgumentException("Input text cannot be null.");
        }
        if (req.cipher() == null || req.mode() == null) {
            throw new IllegalArgumentException("Cipher type and mode (ENCRYPT/DECRYPT) are required.");
        }

        boolean encrypt = switch (req.mode().trim().toUpperCase()) {
            case "ENCRYPT" -> true;
            case "DECRYPT" -> false;
            default -> throw new IllegalArgumentException("Mode must be ENCRYPT or DECRYPT.");
        };

        return switch (req.cipher().trim().toUpperCase()) {
            case "CAESAR" -> caesar.process(req.text(), req.key(), encrypt);
            case "VIGENERE" -> vigenere.process(req.text(), req.key(), encrypt);
            case "PLAYFAIR" -> playfair.process(req.text(), req.key(), encrypt);
            case "ATBASH" -> atbash.process(req.text(), null, encrypt);
            case "HILL" -> hill.process(req.text(), req.key(), encrypt);
            case "RAIL_FENCE" -> railFence.process(req.text(), req.key(), encrypt);
            case "DOUBLE_COLUMNAR" -> doubleColumnar.process(req.text(), req.key(), req.secondaryKey(), encrypt);
            default -> throw new IllegalArgumentException("Unsupported cipher: " + req.cipher());
        };
    }
}