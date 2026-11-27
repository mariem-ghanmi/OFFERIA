package com.offeria.util;

import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;

/** Tests unitaires purs (sans Spring ni base de données). */
class UtilTests {
    private static final String RFC_SECRET = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ"; // "12345678901234567890" (RFC 6238)

    @Test void totpMatchesRfc6238Vector() {
        assertEquals("287082", Totp.code(RFC_SECRET, 59 / 30, 6));
        assertEquals("081804", Totp.code(RFC_SECRET, 1111111109L / 30, 6));
    }

    @Test void totpVerifyAcceptsCurrentWindowAndRejectsOthers() {
        assertTrue(Totp.verify(RFC_SECRET, "287082", 59));
        assertFalse(Totp.verify(RFC_SECRET, "000000", 59));
        assertFalse(Totp.verify(RFC_SECRET, "28708", 59));
        assertFalse(Totp.verify(RFC_SECRET, "287082", 59 + 600));
    }

    @Test void base32RoundTrip() {
        byte[] data = "OFFERIA-2FA".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(data, Totp.base32Decode(Totp.base32Encode(data)));
    }

    @Test void aesGcmRoundTripAndTamperDetection() {
        byte[] key = new byte[32];
        for (int i = 0; i < key.length; i++) key[i] = (byte) i;
        String enc = AesGcm.encrypt(key, "secret-totp");
        assertNotEquals("secret-totp", enc);
        assertEquals("secret-totp", AesGcm.decrypt(key, enc));
        assertNotEquals(enc, AesGcm.encrypt(key, "secret-totp"), "IV aléatoire : deux chiffrements diffèrent");
        byte[] raw = Base64.getDecoder().decode(enc);
        raw[raw.length - 1] ^= 1;
        String tampered = Base64.getEncoder().encodeToString(raw);
        assertThrows(RuntimeException.class, () -> AesGcm.decrypt(key, tampered));
    }

    @Test void passwordPolicy() {
        assertTrue(PasswordPolicy.check("Abcdef#12345", "a@b.tn").isEmpty());
        assertTrue(PasswordPolicy.check("short1A#", "a@b.tn").isPresent());
        assertTrue(PasswordPolicy.check("alllowercase#12345", "a@b.tn").isPresent());
        assertTrue(PasswordPolicy.check("NoSpecialChar12345", "a@b.tn").isPresent());
    }

    @Test void phoneNormalization() {
        assertEquals("+21622123456", PhoneUtil.normalizeTn("22 123 456"));
        assertEquals("+21622123456", PhoneUtil.normalizeTn("+216 22 123 456"));
        assertNull(PhoneUtil.normalizeTn("123"));
    }

    @Test void tokensAreRandomAndHashStable() {
        assertNotEquals(TokenUtil.randomToken(24), TokenUtil.randomToken(24));
        assertEquals(TokenUtil.sha256Hex("x"), TokenUtil.sha256Hex("x"));
        assertEquals(64, TokenUtil.sha256Hex("x").length());
        assertEquals(6, TokenUtil.randomDigits(6).length());
    }
}
