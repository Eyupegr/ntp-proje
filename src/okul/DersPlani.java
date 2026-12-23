package okul;

import meslekler.Ogretmen;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

class DersPlani {
    static final int KAPASITE = 30;
    static final int SUBE_BASINA = 6;
    private Okul okul;

    DersPlani(Okul okul) {
        this.okul = okul;
    }

    static int gerekenOgretmen(int ogrenciSayisi) {
        int subeSayisi = ogrenciSayisi / KAPASITE;
        if (ogrenciSayisi % KAPASITE != 0) {
            subeSayisi++;
        }
        return subeSayisi * SUBE_BASINA;
    }

    List<Ders> hafta(String kod, int sube, Vardiya vardiya) {
        List<Ders> yeni = new ArrayList<>();
        for (int gun = 1; gun <= 5; gun++) {
            // Her gün için vardiyada bir tane boş saat bul.
            for (int i = 0; i < 5; i++) {
                int saat = vardiya.baslangic() + (gun - 1 + i) % 5;
                Ders ders = new Ders(kod, sube, DayOfWeek.of(gun), saat);
                if (uygun(ders)) {
                    yeni.add(ders);
                    break;
                }
            }
            if (yeni.size() < gun) {
                throw new OkulHatasi("Uygun ders saati yok. Vardiyayı veya randevuları kontrol edin.");
            }
        }
        return yeni;
    }

    private boolean uygun(Ders yeni) {
        for (Ders ders : okul.dersler) {
            // Programı değişen öğretmenin eski dersi kaldırılacak.
            if (ders.ogretmen().equals(yeni.ogretmen())) {
                continue;
            }
            if (ders.sube() == yeni.sube() && ders.ayniSaat(yeni)) {
                return false;
            }
        }
        for (Randevu r : okul.randevular) {
            if (r.tarih().isBefore(LocalDate.now())) {
                continue;
            }
            if (r.tarih().getDayOfWeek() != yeni.gun() || r.saat() != yeni.saat()) {
                continue;
            }
            if (r.ogretmen().equals(yeni.ogretmen())) {
                return false;
            }
            if (!r.bos() && okul.ogrenci(r.ogrenci()).sube() == yeni.sube()) {
                return false;
            }
        }
        return true;
    }

    List<Ders> program(Oturum oturum, String kod) {
        List<Ders> sonuc = new ArrayList<>();
        if (okul.bul(kod) instanceof Ogretmen) {
            oturum.ogretmen(kod);
            for (Ders ders : okul.dersler) {
                if (ders.ogretmen().equals(kod)) {
                    sonuc.add(ders);
                }
            }
        } else {
            int sube = oturum.ogrenci(kod).sube();
            for (Ders ders : okul.dersler) {
                if (ders.sube() == sube) {
                    sonuc.add(ders);
                }
            }
        }
        return sirala(sonuc);
    }

    // Önce pazartesiden cumaya, sonra erken saatten geç saate doğru ilerle.
    List<Ders> sirala(List<Ders> dersler) {
        List<Ders> sonuc = new ArrayList<>();
        for (int gun = 1; gun <= 5; gun++) {
            for (int saat = 8; saat <= 17; saat++) {
                for (Ders ders : dersler) {
                    if (ders.gun().getValue() == gun && ders.saat() == saat) {
                        sonuc.add(ders);
                    }
                }
            }
        }
        return sonuc;
    }

    void vardiyaAta(Oturum oturum, String kod, Vardiya vardiya) {
        oturum.yetki(oturum.yonetim());
        Ogretmen ogretmen = oturum.ogretmen(kod);
        for (Randevu r : okul.randevular) {
            if (r.ogretmen().equals(kod) && !r.tarih().isBefore(LocalDate.now())) {
                if (!vardiya.gorusmeyeUygun(r.saat())) {
                    throw new OkulHatasi("Önce vardiya dışında kalan randevu saatlerini kapatın.");
                }
            }
        }
        List<Ders> eski = program(oturum, kod);
        int sube = eski.get(0).sube();
        List<Ders> yeni = hafta(kod, sube, vardiya);
        okul.dersler.removeAll(eski);
        okul.dersler.addAll(yeni);
        ogretmen.vardiyaAta(vardiya);
    }

    void tasi(Oturum oturum, String kod, DayOfWeek gun, int saat) {
        oturum.yetki(oturum.yonetim());
        Ogretmen ogretmen = oturum.ogretmen(kod);
        if (!ogretmen.vardiya().icerir(saat)) {
            throw new OkulHatasi("Ders vardiya dışında olamaz.");
        }
        for (int i = 0; i < okul.dersler.size(); i++) {
            Ders eski = okul.dersler.get(i);
            if (eski.ogretmen().equals(kod) && eski.gun() == gun) {
                Ders yeni = new Ders(kod, eski.sube(), gun, saat);
                if (!uygun(yeni)) {
                    throw new OkulHatasi("Şubenin dersi veya randevu ile çakışıyor.");
                }
                okul.dersler.set(i, yeni);
                return;
            }
        }
        throw new OkulHatasi("Bu gün ders yok.");
    }

    boolean izinli(String kod, LocalDate gun) {
        for (Izin izin : okul.izinler) {
            if (izin.ogretmen().equals(kod) && izin.tarih().equals(gun)
                    && izin.durum() == Izin.Durum.ONAYLANDI) {
                return true;
            }
        }
        return false;
    }
}
