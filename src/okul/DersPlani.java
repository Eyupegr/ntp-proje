package okul;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

import static okul.OkulHatasi.gerekli;

final class DersPlani {
    static final int KAPASITE = 30;
    static final int SUBE_BASINA = 5;
    private final Okul okul;

    DersPlani(Okul okul) { this.okul = okul; }

    static int gerekenOgretmen(int ogrenciSayisi) {
        return Math.ceilDiv(ogrenciSayisi, KAPASITE) * SUBE_BASINA;
    }

    // Her gün farklı bir saatten başlayarak vardiyadaki boş saatleri dolaş.
    List<Ders> hafta(String kod, int sube, Vardiya vardiya) {
        List<Ders> yeni = new ArrayList<>();
        for (int gun = 1; gun <= 5; gun++) {
            Ders secilen = null;
            for (int i = 0; i < 5; i++) {
                int saat = vardiya.baslangic() + (gun - 1 + i) % 5;
                Ders aday = new Ders(kod, sube, DayOfWeek.of(gun), saat);
                if (uygun(aday)) {
                    secilen = aday;
                    break;
                }
            }
            gerekli(secilen != null, "Uygun ders saati yok. Randevuları veya vardiyayı kontrol edin.");
            yeni.add(secilen);
        }
        return yeni;
    }

    // Aynı öğretmenin o günkü eski dersi, yeni ders kaydedilirken değiştirilecek.
    private boolean uygun(Ders aday) {
        boolean sinifDolu = okul.dersler.stream().anyMatch(d -> d.sube() == aday.sube()
                && !d.ogretmen().equals(aday.ogretmen()) && d.ayniSaat(aday));
        boolean randevuVar = okul.randevular.stream().anyMatch(r -> !r.tarih().isBefore(LocalDate.now())
                && r.tarih().getDayOfWeek() == aday.gun() && r.saat() == aday.saat()
                && (r.ogretmen().equals(aday.ogretmen())
                || (!r.bos() && okul.bul(r.ogrenci(), Ogrenci.class).sube() == aday.sube())));
        return !sinifDolu && !randevuVar;
    }

    List<Ders> program(Oturum oturum, String kod) {
        if (okul.bul(kod) instanceof Ogretmen) {
            oturum.ogretmen(kod);
            return sirala(okul.dersler.stream().filter(d -> d.ogretmen().equals(kod)).toList());
        }
        int sube = oturum.ogrenci(kod).sube();
        return sirala(okul.dersler.stream().filter(d -> d.sube() == sube).toList());
    }

    List<Ders> sirala(List<Ders> dersler) {
        return dersler.stream().sorted(Comparator.comparing(Ders::gun)
                .thenComparingInt(Ders::saat).thenComparingInt(Ders::sube)).toList();
    }

    void vardiyaAta(Oturum oturum, String kod, Vardiya vardiya) {
        oturum.yetki(oturum.yonetim());
        Ogretmen ogretmen = oturum.ogretmen(kod);
        gerekli(okul.randevular.stream().noneMatch(r -> r.ogretmen().equals(kod)
                && !r.tarih().isBefore(LocalDate.now()) && !vardiya.gorusmeyeUygun(r.saat())),
                "Önce yeni vardiyanın dışında kalan randevu saatlerini kapatın.");
        int sube = program(oturum, kod).getFirst().sube();
        List<Ders> yeni = hafta(kod, sube, vardiya);
        okul.dersler.removeIf(d -> d.ogretmen().equals(kod));
        okul.dersler.addAll(yeni);
        ogretmen.vardiyaAta(vardiya);
    }

    void tasi(Oturum oturum, String kod, DayOfWeek gun, int saat) {
        oturum.yetki(oturum.yonetim());
        Ogretmen ogretmen = oturum.ogretmen(kod);
        gerekli(ogretmen.vardiya().icerir(saat), "Ders vardiya dışında olamaz.");
        Ders eski = program(oturum, kod).stream().filter(d -> d.gun() == gun).findFirst()
                .orElseThrow(() -> new OkulHatasi("Bu gün ders yok."));
        Ders yeni = new Ders(kod, eski.sube(), gun, saat);
        gerekli(uygun(yeni), "Şubenin dersi veya randevu ile çakışıyor.");
        okul.dersler.set(okul.dersler.indexOf(eski), yeni);
    }

    boolean izinli(String kod, LocalDate gun) {
        return okul.izinler.stream().anyMatch(i -> i.ogretmen().equals(kod) && i.tarih().equals(gun)
                && i.durum() == Izin.Durum.ONAYLANDI);
    }
}
