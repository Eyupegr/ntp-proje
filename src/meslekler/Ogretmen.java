package meslekler;

import okul.Calisan;
import okul.OkulHatasi;
import okul.Rol;
import okul.Vardiya;

public final class Ogretmen extends Calisan {
    private String brans;
    private Vardiya vardiya;

    public Ogretmen(String kod, String ad, String parola, String brans, Vardiya vardiya) {
        super(kod, ad, parola, 10000);
        bransAta(brans);
        this.vardiya = vardiya;
    }

    @Override
    public Rol rol() { return Rol.OGRETMEN; }

    public String brans() { return brans; }
    public Vardiya vardiya() { return vardiya; }
    public void bransAta(String ad) { brans = OkulHatasi.metin(ad); }
    public void vardiyaAta(Vardiya yeni) { vardiya = yeni; }
}
