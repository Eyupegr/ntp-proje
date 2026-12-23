package okul;

import meslekler.Ogretmen;

class Oturum {
    private Okul okul;
    private Kisi kisi;

    Oturum(Okul okul, Kisi kisi) {
        this.okul = okul;
        this.kisi = kisi;
    }

    Kisi kisi() {
        return kisi;
    }

    String kod() {
        return kisi.kod();
    }

    Rol rol() {
        return kisi.rol();
    }

    boolean rektor() {
        return rol() == Rol.REKTOR;
    }

    boolean mali() {
        return rektor() || rol() == Rol.MUDUR;
    }

    boolean yonetim() {
        return mali() || rol() == Rol.YARDIMCI;
    }

    boolean aile() {
        return rol() == Rol.OGRENCI || rol() == Rol.VELI;
    }

    void yetki(boolean izin) {
        if (!izin) {
            throw new OkulHatasi("Bu işlem için yetkiniz yok.");
        }
    }

    Ogrenci ogrenci(String kod) {
        String bagli = kisi.kod();
        if (kisi instanceof Veli) {
            Veli veli = (Veli) kisi;
            bagli = veli.ogrenciKodu();
        }
        if (!yonetim()) {
            yetki(aile() && bagli.equals(kod));
        }
        return okul.ogrenci(kod);
    }

    Ogretmen ogretmen(String kod) {
        if (!yonetim()) {
            yetki(rol() == Rol.OGRETMEN && kisi.kod().equals(kod));
        }
        return okul.ogretmen(kod);
    }
}
