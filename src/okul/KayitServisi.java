package okul;

import java.math.BigDecimal;

final class KayitServisi {
    private final Okul okul;
    private final Oturum oturum;

    KayitServisi(Okul okul, Oturum oturum) {
        this.okul = okul;
        this.oturum = oturum;
    }

    Ogrenci ogrenciEkle(String kod, String ad, String parola, BigDecimal ucret) {
        oturum.yetki(oturum.mali());
        int sube = okul.liste(Ogrenci.class).size() / DersPlani.KAPASITE + 1;
        Ogrenci ogrenci = new Ogrenci(kod, ad, parola, sube, ucret);
        okul.ekle(ogrenci);
        return ogrenci;
    }

    void kaydet(Kisi kisi) {
        oturum.yetki(oturum.rektor() || (oturum.mali() && !(kisi instanceof Rektor || kisi instanceof Mudur)));
        OkulHatasi.gerekli(!(kisi instanceof Ogrenci), "Öğrenci kayıt işlemini kullanın.");
        if (kisi instanceof Veli veli) okul.bul(veli.ogrenciKodu(), Ogrenci.class);
        if (kisi instanceof Ogretmen ogretmen) {
            int sube = okul.liste(Ogretmen.class).size() / DersPlani.SUBE_BASINA + 1;
            var dersler = new DersPlani(okul).hafta(ogretmen.kod(), sube, ogretmen.vardiya());
            okul.ekle(kisi);
            okul.dersler.addAll(dersler);
        } else {
            okul.ekle(kisi);
        }
    }

    void sifreDegistir(String kod, String parola) {
        oturum.yetki(oturum.rektor() || kod.equals(oturum.kod()));
        okul.bul(kod).sifreDegistir(parola);
    }

    void adDegistir(String kod, String ad) {
        oturum.yetki(oturum.rektor());
        okul.bul(kod).adDegistir(ad);
    }

    void veliBagla(String kod, String ogrenci) {
        oturum.yetki(oturum.rektor());
        okul.bul(kod, Veli.class).bagla(okul.bul(ogrenci, Ogrenci.class));
    }

    void bransDegistir(String kod, String brans) {
        oturum.yetki(oturum.rektor());
        okul.bul(kod, Ogretmen.class).bransAta(brans);
    }
}
