package okul;

import meslekler.Ogretmen;

import java.time.LocalDate;
import java.time.LocalDateTime;

class   TakvimServisi {
    private Okul okul;
    private Oturum oturum;
    private DersPlani plan;

    TakvimServisi(Okul okul, Oturum oturum) {
        this.okul = okul;
        this.oturum = oturum;
        plan = new DersPlani(okul);
    }

    private void isGunu(LocalDate tarih) {
        if (tarih.isBefore(LocalDate.now()) || tarih.getDayOfWeek().getValue() > 5) {
            throw new OkulHatasi("Bugün veya ileride bir hafta içi günü seçin.");
        }
    }

    void izinIste(String kod, LocalDate tarih, String mazeret) {
        oturum.ogretmen(kod);
        isGunu(tarih);
        for (Izin izin : okul.izinler) {
            if (izin.ogretmen().equals(kod) && izin.tarih().equals(tarih)
                    && izin.durum() != Izin.Durum.REDDEDILDI) {
                throw new OkulHatasi("O gün için izin kaydı var.");
            }
        }
        okul.izinler.add(new Izin(kod, tarih, mazeret));
    }

    void kararVer(Izin izin, boolean onay) {
        oturum.yetki(oturum.yonetim());
        if (!okul.izinler.contains(izin)) {
            throw new OkulHatasi("İzin bulunamadı.");
        }
        if (!onay) {
            izin.kararVer(Izin.Durum.REDDEDILDI);
            return;
        }
        if (izin.durum() == Izin.Durum.ONAYLANDI) {
            return;
        }
        if (plan.izinli(izin.ogretmen(), izin.tarih())) {
            throw new OkulHatasi("O gün için zaten onaylanmış izin var.");
        }
        for (Randevu r : okul.randevular) {
            if (r.ogretmen().equals(izin.ogretmen()) && r.tarih().equals(izin.tarih()) && !r.bos()) {
                throw new OkulHatasi("Önce o günün dolu randevularını iptal edin.");
            }
        }
        izin.kararVer(Izin.Durum.ONAYLANDI);
    }

    Randevu saatAc(String kod, LocalDate tarih, int saat) {
        Ogretmen ogretmen = oturum.ogretmen(kod);
        isGunu(tarih);
        if (!ogretmen.vardiya().gorusmeyeUygun(saat)) {
            throw new OkulHatasi("Saat vardiya dışında.");
        }
        if (!tarih.atTime(saat, 0).isAfter(LocalDateTime.now())) {
            throw new OkulHatasi("Bu saat geçmiş.");
        }
        if (plan.izinli(kod, tarih)) {
            throw new OkulHatasi("Öğretmen o gün izinli.");
        }
        for (Ders ders : okul.dersler) {
            if (ders.ogretmen().equals(kod) && ders.gun() == tarih.getDayOfWeek() && ders.saat() == saat) {
                throw new OkulHatasi("Öğretmenin dersi var.");
            }
        }
        for (Randevu r : okul.randevular) {
            if (r.ogretmen().equals(kod) && r.tarih().equals(tarih) && r.saat() == saat) {
                throw new OkulHatasi("Bu saat zaten açık.");
            }
        }
        Randevu yeni = new Randevu(kod, tarih, saat);
        okul.randevular.add(yeni);
        return yeni;
    }

    boolean uygun(Randevu r, Ogrenci ogrenci) {
        if (!r.bos() || plan.izinli(r.ogretmen(), r.tarih())) {
            return false;
        }
        if (!r.tarih().atTime(r.saat(), 0).isAfter(LocalDateTime.now())) {
            return false;
        }

        boolean kendiOgretmeni = false;
        for (Ders ders : okul.dersler) {
            if (ders.sube() != ogrenci.sube()) {
                continue;
            }
            if (ders.ogretmen().equals(r.ogretmen())) {
                kendiOgretmeni = true;
            }
            if (ders.gun() == r.tarih().getDayOfWeek() && ders.saat() == r.saat()) {
                return false;
            }
        }
        for (Randevu diger : okul.randevular) {
            if (ogrenci.kod().equals(diger.ogrenci()) && diger.tarih().equals(r.tarih())
                    && diger.saat() == r.saat()) {
                return false;
            }
        }
        return kendiOgretmeni;
    }

    void ayir(Randevu r, String kod) {
        Ogrenci ogrenci = oturum.ogrenci(kod);
        if (!okul.randevular.contains(r) || !uygun(r, ogrenci)) {
            throw new OkulHatasi("Randevu uygun değil.");
        }
        r.ayir(kod);
    }

    void iptal(Randevu r) {
        if (oturum.aile()) {
            if (r.bos()) {
                throw new OkulHatasi("Boş randevu.");
            }
            oturum.ogrenci(r.ogrenci());
        } else {
            oturum.ogretmen(r.ogretmen());
        }
        r.iptal();
    }

    void saatKapat(Randevu r) {
        oturum.ogretmen(r.ogretmen());
        if (!r.bos()) {
            throw new OkulHatasi("Önce randevuyu iptal edin.");
        }
        okul.randevular.remove(r);
    }
}
