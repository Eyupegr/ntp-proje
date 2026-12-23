package okul;

public final class OkulHatasi extends RuntimeException {
    public OkulHatasi(String mesaj) {
        super(mesaj);
    }

    static void gerekli(boolean uygun, String mesaj) {
        if (!uygun) throw new OkulHatasi(mesaj);
    }

    public static String metin(String deger) {
        gerekli(deger != null && !deger.isBlank() && deger.length() <= 100,
                "1 ile 100 karakter arasında bir değer girin.");
        return deger.strip();
    }
}
