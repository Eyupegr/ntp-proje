package okul;

import java.io.Serializable;
import java.time.LocalDate;

public final class Izin implements Serializable {
    public enum Durum { BEKLIYOR, ONAYLANDI, REDDEDILDI }

    private final String ogretmen;
    private final LocalDate tarih;
    private final String mazeret;
    private Durum durum = Durum.BEKLIYOR;

    Izin(String ogretmen, LocalDate tarih, String mazeret) {
        this.ogretmen = ogretmen;
        this.tarih = tarih;
        this.mazeret = OkulHatasi.metin(mazeret);
    }

    public String ogretmen() { return ogretmen; }
    public LocalDate tarih() { return tarih; }
    public String mazeret() { return mazeret; }
    public Durum durum() { return durum; }
    void kararVer(Durum durum) { this.durum = durum; }
}
