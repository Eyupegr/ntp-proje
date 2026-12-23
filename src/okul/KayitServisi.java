package okul;

import meslekler.Mudur;
import meslekler.Ogretmen;
import meslekler.Rektor;

import java.math.BigDecimal;
import java.util.List;

class KayitServisi {
    private Okul okul;
    private Oturum oturum;

    KayitServisi(Okul okul, Oturum oturum) {
        this.okul = okul;
        this.oturum = oturum;
    }

    Ogrenci ogrenciEkle(String kod, String ad, String parola, BigDecimal ucret) {
        oturum.yetki(oturum.mali());
        int sayi = okul.kisiler(Rol.OGRENCI).size();
        int sube = sayi / DersPlani.KAPASITE + 1;
        Ogrenci ogrenci = new Ogrenci(kod, ad, parola, sube, ucret);
        okul.ekle(ogrenci);
        return ogrenci;
    }

    void kaydet(Kisi kisi) {
        oturum.yetki(oturum.mali());
        if (kisi instanceof Rektor || kisi instanceof Mudur) {
            oturum.yetki(oturum.rektor());
        }
        if (kisi instanceof Ogrenci) {
            throw new OkulHatasi("Öğrenci kayıt işlemini kullanın.");
        }
        if (kisi instanceof Veli) {
            Veli veli = (Veli) kisi;
            okul.ogrenci(veli.ogrenciKodu());
        }
        if (kisi instanceof Ogretmen) {
            Ogretmen ogretmen = (Ogretmen) kisi;
            int sayi = okul.kisiler(Rol.OGRETMEN).size();
            int sube = sayi / DersPlani.SUBE_BASINA + 1;
            DersPlani plan = new DersPlani(okul);
            List<Ders> dersler = plan.hafta(ogretmen.kod(), sube, ogretmen.vardiya());
            okul.ekle(ogretmen);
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
        Veli veli = (Veli) okul.bul(kod, Rol.VELI);
        veli.bagla(okul.ogrenci(ogrenci));
    }

    void bransDegistir(String kod, String brans) {
        oturum.yetki(oturum.rektor());
        okul.ogretmen(kod).bransAta(brans);
    }
}
