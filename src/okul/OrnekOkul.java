package okul;

import meslekler.*;

import java.math.BigDecimal;
import java.time.*;

final class OrnekOkul {
    static final String PAROLA = "okul26";

    static void eskiKodlariGuncelle(Okul okul) {
        boolean eskiOrnek = false;
        for (Kisi kisi : okul.kisiler(Rol.OGRETMEN)) {
            if (kisi.kod().equals("ogretmen") && kisi.ad().equals("SUAT UĞURLU")) {
                eskiOrnek = true;
            }
        }
        if (!eskiOrnek) {
            return;
        }
        okul.ogretmenKoduGuncelle("ogretmen", "ntp", "Nesne Tabanlı Programlama Temelleri");
        okul.ogretmenKoduGuncelle("turkce", "veri", "Veri Yapıları ve Algoritmalar");
        okul.ogretmenKoduGuncelle("fen", "cebir", "Lineer Cebir");
        okul.ogretmenKoduGuncelle("spor", "mantik", "Sayısal Mantık Tasarımı");
        okul.ogretmenKoduGuncelle("muzik", "ingilizce", "Mesleki İngilizce");
    }

    static Okul olustur() {
        Okul okul = new Okul(new Rektor("rektor", "Aylin Kaya", PAROLA));
        Oturum yonetici = okul.giris("rektor", PAROLA);
        KayitServisi kayit = new KayitServisi(okul, yonetici);
        kayit.kaydet(new Mudur("mudur", "Emre Koç", PAROLA));
        kayit.kaydet(new MudurYardimcisi("yardimci", "Sinem Yıldız", PAROLA));
        kayit.kaydet(new Ogretmen("ntp", "SUAT UĞURLU", PAROLA, "Nesne Tabanlı Programlama Temelleri", Vardiya.SABAH));
        kayit.kaydet(new Ogretmen("veri", "Mert Aslan", PAROLA, "Veri Yapıları ve Algoritmalar", Vardiya.SABAH));
        kayit.kaydet(new Ogretmen("cebir", "İpek Kılıç", PAROLA, "Lineer Cebir", Vardiya.SABAH));
        kayit.kaydet(new Ogretmen("mantik", "Ege Bulut", PAROLA, "Sayısal Mantık Tasarımı", Vardiya.OGLE));
        kayit.kaydet(new Ogretmen("ingilizce", "Gül Uçar", PAROLA, "Mesleki İngilizce", Vardiya.OGLE));
        kayit.kaydet(new Ogretmen("istatistik", "Elif Demir", PAROLA, "Olasılık ve İstatistik", Vardiya.OGLE));
        Ogrenci ada = kayit.ogrenciEkle("ogrenci", "Ada Yılmaz", PAROLA, BigDecimal.valueOf(12000));
        kayit.ogrenciEkle("berk", "Berk Türk", PAROLA, BigDecimal.valueOf(12000));
        kayit.ogrenciEkle("cem", "Cem Aydın", PAROLA, BigDecimal.valueOf(12000));
        kayit.ogrenciEkle("duru", "Duru Demir", PAROLA, BigDecimal.valueOf(12000));
        kayit.kaydet(new Veli("veli", "Selin Yılmaz", PAROLA, ada));
        kayit.kaydet(new Kantinci("kantinci", "Ali Keskin", PAROLA, BigDecimal.valueOf(9000)));
        kayit.kaydet(new Temizlikci("temizlik", "Bilge Ak", PAROLA, BigDecimal.valueOf(8000)));
        kayit.kaydet(new Guvenlik("guvenlik", "Umut Çelik", PAROLA, BigDecimal.valueOf(9000)));
        kayit.kaydet(new Memur("memur", "Can Eren", PAROLA, BigDecimal.valueOf(9500)));

        TakvimServisi takvim = new TakvimServisi(okul, yonetici);
        LocalDate pazartesi = LocalDate.now().plusWeeks(1).with(DayOfWeek.MONDAY);
        takvim.saatAc("ntp", pazartesi, 11);
        takvim.saatAc("ntp", pazartesi, 12);
        takvim.saatAc("ntp", pazartesi.plusDays(1), 12);
        takvim.saatAc("ntp", pazartesi.plusDays(2), 9);
        takvim.saatAc("ntp", pazartesi.plusDays(3), 10);
        takvim.saatAc("ntp", pazartesi.plusDays(4), 11);
        return okul;
    }
}
