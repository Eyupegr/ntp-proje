package okul;

import java.math.BigDecimal;
import java.time.*;

final class OrnekOkul {
    static final String PAROLA = "okul26";

    static Okul olustur() {
        Okul okul = new Okul(new Rektor("rektor", "Aylin Kaya", PAROLA));
        Oturum yonetici = okul.giris("rektor", PAROLA);
        KayitServisi kayit = new KayitServisi(okul, yonetici);
        kayit.kaydet(new Mudur("mudur", "Emre Koç", PAROLA));
        kayit.kaydet(new MudurYardimcisi("yardimci", "Sinem Yıldız", PAROLA));
        kayit.kaydet(new Ogretmen("ogretmen", "Deniz Aksoy", PAROLA, "Matematik", Vardiya.SABAH));
        kayit.kaydet(new Ogretmen("turkce", "Mert Aslan", PAROLA, "Türkçe", Vardiya.SABAH));
        kayit.kaydet(new Ogretmen("fen", "İpek Kılıç", PAROLA, "Fen", Vardiya.SABAH));
        kayit.kaydet(new Ogretmen("spor", "Ege Bulut", PAROLA, "Beden eğitimi", Vardiya.OGLE));
        kayit.kaydet(new Ogretmen("muzik", "Gül Uçar", PAROLA, "Müzik", Vardiya.OGLE));
        Ogrenci ada = kayit.ogrenciEkle("ogrenci", "Ada Yılmaz", PAROLA, BigDecimal.valueOf(12000));
        kayit.ogrenciEkle("berk", "Berk Türk", PAROLA, BigDecimal.valueOf(12000));
        kayit.ogrenciEkle("cem", "Cem Aydın", PAROLA, BigDecimal.valueOf(12000));
        kayit.ogrenciEkle("duru", "Duru Demir", PAROLA, BigDecimal.valueOf(12000));
        kayit.kaydet(new Veli("veli", "Selin Yılmaz", PAROLA, ada));
        kayit.kaydet(new Kantinci("kantinci", "Ali Keskin", PAROLA, BigDecimal.valueOf(9000)));
        kayit.kaydet(new Temizlikci("temizlik", "Bilge Ak", PAROLA, BigDecimal.valueOf(8000)));
        kayit.kaydet(new Guvenlik("guvenlik", "Umut Çelik", PAROLA, BigDecimal.valueOf(9000)));
        kayit.kaydet(new Memur("memur", "Can Eren", PAROLA, BigDecimal.valueOf(9500)));

        OgrenciIsleri isler = new OgrenciIsleri(okul, yonetici);
        Kulup bilim = isler.kulupAc("Bilim");
        isler.uyelik(bilim, ada.kod(), true);
        isler.etkinlikEkle(bilim, new Etkinlik("Gökyüzü gözlemi", LocalDate.now().plusDays(7)));
        isler.etkinlikEkle(bilim, new Etkinlik("Robot atölyesi", LocalDate.now().plusDays(14)));
        isler.etkinlikEkle(isler.kulupAc("Tiyatro"), new Etkinlik("Sahne provası", LocalDate.now().plusDays(9)));
        YearMonth ay = YearMonth.now();
        isler.puanGir(ay, "ogrenci", 96);
        isler.puanGir(ay, "berk", 81);
        isler.puanGir(ay, "cem", 92);
        isler.puanGir(ay, "duru", 88);
        TakvimServisi takvim = new TakvimServisi(okul, yonetici);
        LocalDate pazartesi = LocalDate.now().with(java.time.temporal.TemporalAdjusters.next(DayOfWeek.MONDAY));
        takvim.saatAc("ogretmen", pazartesi, 11);
        takvim.saatAc("ogretmen", pazartesi, 12);
        return okul;
    }
}
