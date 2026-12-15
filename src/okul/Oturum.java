package okul;

import static okul.OkulHatasi.gerekli;

final class Oturum {
    private final Okul okul;
    private final Kisi kisi;

    Oturum(Okul okul, Kisi kisi) {
        this.okul = okul;
        this.kisi = kisi;
    }

    Kisi kisi() { return kisi; }
    String kod() { return kisi.kod(); }
    Rol rol() { return kisi.rol(); }
    boolean rektor() { return rol() == Rol.REKTOR; }
    boolean mali() { return rektor() || rol() == Rol.MUDUR; }
    boolean yonetim() { return mali() || rol() == Rol.YARDIMCI; }
    boolean aile() { return rol() == Rol.OGRENCI || rol() == Rol.VELI; }

    void yetki(boolean izin) {
        gerekli(izin, "Bu işlem için yetkiniz yok.");
    }

    Ogrenci ogrenci(String kod) {
        String bagli = kisi instanceof Veli veli ? veli.ogrenciKodu() : kisi.kod();
        yetki(yonetim() || (aile() && bagli.equals(kod)));
        return okul.bul(kod, Ogrenci.class);
    }

    Ogretmen ogretmen(String kod) {
        yetki(yonetim() || (kisi instanceof Ogretmen && kod().equals(kod)));
        return okul.bul(kod, Ogretmen.class);
    }
}
