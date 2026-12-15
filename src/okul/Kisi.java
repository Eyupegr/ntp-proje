package okul;

import java.io.Serializable;

public abstract class Kisi implements Serializable {
    private final String kod;
    private String ad;
    private Sifre sifre;

    protected Kisi(String kod, String ad, String parola) {
        OkulHatasi.gerekli(kod.matches("[a-z0-9_]{2,24}"), "Kod için 2–24 küçük Latin harfi, rakam veya _ kullanın.");
        this.kod = kod;
        adDegistir(ad);
        sifreDegistir(parola);
    }

    public abstract Rol rol();

    public final String kod() { return kod; }
    public final String ad() { return ad; }
    final boolean dogrula(String parola) { return sifre.dogru(parola); }
    final void adDegistir(String ad) { this.ad = OkulHatasi.metin(ad); }
    final void sifreDegistir(String parola) { sifre = new Sifre(parola); }

    @Override
    public String toString() {
        return kod + "  " + ad + " (" + rol() + ")";
    }
}
