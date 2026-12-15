package okul;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.Serializable;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

final class Sifre implements Serializable {
    private final byte[] tuz = new byte[16];
    private final byte[] ozet;

    Sifre(String parola) {
        OkulHatasi.gerekli(parola.length() >= 6, "Şifre en az 6 karakter olmalı.");
        new SecureRandom().nextBytes(tuz);
        ozet = hesapla(parola);
    }

    boolean dogru(String parola) {
        return MessageDigest.isEqual(ozet, hesapla(parola));
    }

    private byte[] hesapla(String parola) {
        PBEKeySpec veri = new PBEKeySpec(parola.toCharArray(), tuz, 120_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(veri).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Şifre özeti oluşturulamadı.", e);
        } finally {
            veri.clearPassword();
        }
    }
}
