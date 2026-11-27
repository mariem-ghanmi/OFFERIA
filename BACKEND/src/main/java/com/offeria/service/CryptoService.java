package com.offeria.service;

import com.offeria.config.AppProperties;
import com.offeria.util.AesGcm;
import org.springframework.stereotype.Service;
import java.util.Base64;

@Service
public class CryptoService {
    private final byte[] key;

    public CryptoService(AppProperties props) {
        String k = props.crypto().key();
        byte[] b;
        try {
            b = k == null ? new byte[0] : Base64.getDecoder().decode(k);
        } catch (IllegalArgumentException e) {
            b = new byte[0];
        }
        if (b.length != 32) {
            throw new IllegalStateException("OFFERIA_CRYPTO_KEY doit être une clé de 32 octets encodée en Base64 (voir BACKEND/.env.example).");
        }
        this.key = b;
    }

    public String encrypt(String plain) { return AesGcm.encrypt(key, plain); }
    public String decrypt(String enc) { return AesGcm.decrypt(key, enc); }
}
