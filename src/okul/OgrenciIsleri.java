package okul;

import java.math.BigDecimal;
import java.time.YearMonth;

final class OgrenciIsleri {
    private final Okul okul;
    private final Oturum oturum;

    OgrenciIsleri(Okul okul, Oturum oturum) {
        this.okul = okul;
        this.oturum = oturum;
    }

    Kulup kulupAc(String ad) {
        oturum.yetki(oturum.yonetim());
        Kulup yeni = new Kulup(ad);
        OkulHatasi.gerekli(okul.kulupler.stream().noneMatch(k -> k.ad().equalsIgnoreCase(yeni.ad())),
                "Bu kulüp zaten var.");
        okul.kulupler.add(yeni);
        return yeni;
    }

    void uyelik(Kulup kulup, String kod, boolean katil) {
        oturum.ogrenci(kod);
        kulup.uyelik(kod, katil);
    }

    void etkinlikEkle(Kulup kulup, Etkinlik etkinlik) {
        oturum.yetki(oturum.yonetim());
        kulup.etkinlikEkle(etkinlik);
    }

    void etkinlikSil(Kulup kulup, Etkinlik etkinlik) {
        oturum.yetki(oturum.yonetim());
        kulup.etkinlikSil(etkinlik);
    }

    void butceAyarla(BigDecimal tutar) {
        oturum.yetki(oturum.mali());
        okul.bedelAta(tutar);
    }

    void puanGir(YearMonth ay, String kod, int puan) {
        oturum.yetki(oturum.yonetim());
        okul.bul(kod, Ogrenci.class);
        OkulHatasi.gerekli(puan >= 0 && puan <= 100, "Puan 0–100 aralığında olmalı.");
        okul.sinavlar.computeIfAbsent(ay, DenemeSinavi::new).puanGir(kod, puan);
    }

    void puanSil(YearMonth ay, String kod) {
        oturum.yetki(oturum.yonetim());
        OkulHatasi.gerekli(okul.sinavlar.containsKey(ay), "Bu aya ait deneme bulunamadı.");
        okul.sinavlar.get(ay).puanSil(kod);
    }
}
