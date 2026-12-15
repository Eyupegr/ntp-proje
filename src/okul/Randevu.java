package okul;

import java.io.Serializable;
import java.time.LocalDate;

public final class Randevu implements Serializable {
    private final String ogretmen;
    private final LocalDate tarih;
    private final int saat;
    private String ogrenci;

    Randevu(String ogretmen, LocalDate tarih, int saat) {
        this.ogretmen = ogretmen;
        this.tarih = tarih;
        this.saat = saat;
    }

    public String ogretmen() { return ogretmen; }
    public LocalDate tarih() { return tarih; }
    public int saat() { return saat; }
    public String ogrenci() { return ogrenci; }
    public boolean bos() { return ogrenci == null; }
    void ayir(String kod) { ogrenci = kod; }
    void iptal() { ogrenci = null; }
}
