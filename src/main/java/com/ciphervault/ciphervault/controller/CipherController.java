package com.ciphervault.ciphervault.controller;

import com.ciphervault.ciphervault.dto.CipherRequest;
import com.ciphervault.ciphervault.dto.CipherResponse;
import com.ciphervault.ciphervault.service.CipherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cipher")
public class CipherController {

    private final CipherService cipherService;

    public CipherController(CipherService cipherService) {
        this.cipherService = cipherService;
    }

    @PostMapping("/process")
    public ResponseEntity<CipherResponse> processCipher(@RequestBody CipherRequest request) {
        try {
            String output = cipherService.execute(request);
            return ResponseEntity.ok(CipherResponse.ok(output));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(CipherResponse.error(e.getMessage()));
        }
    }
}