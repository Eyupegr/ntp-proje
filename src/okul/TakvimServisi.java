package okul;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static okul.OkulHatasi.gerekli;

final class TakvimServisi {
    private final Okul okul;
    private final Oturum oturum;
    private final DersPlani plan;

    TakvimServisi(Okul okul, Oturum oturum) {
        this.okul = okul;
        this.oturum = oturum;
        this.plan = new DersPlani(okul);
    }

    private void isGunu(LocalDate tarih) {
        gerekli(!tarih.isBefore(LocalDate.now()) && tarih.getDayOfWeek().getValue() <= 5,
                "Bugün veya ileride bir hafta içi günü seçin.");
    }

    void izinIste(String kod, LocalDate tarih, String mazeret) {
        oturum.ogretmen(kod);
        isGunu(tarih);
        gerekli(okul.izinler.stream().noneMatch(i -> i.ogretmen().equals(kod) && i.tarih().equals(tarih)
                && i.durum() != Izin.Durum.REDDEDILDI), "O gün için izin kaydı var.");
        okul.izinler.add(new Izin(kod, tarih, mazeret));
    }

    void kararVer(Izin izin, boolean onay) {
        oturum.yetki(oturum.yonetim());
        gerekli(okul.izinler.contains(izin), "İzin bulunamadı.");
        if (onay) {
            gerekli(okul.izinler.stream().noneMatch(i -> i != izin && i.ogretmen().equals(izin.ogretmen())
                    && i.tarih().equals(izin.tarih()) && i.durum() == Izin.Durum.ONAYLANDI),
                    "O gün için zaten onaylanmış izin var.");
            gerekli(okul.randevular.stream().noneMatch(r -> r.ogretmen().equals(izin.ogretmen())
                    && r.tarih().equals(izin.tarih()) && !r.bos()), "Önce o günün dolu randevularını iptal edin.");
        }
        izin.kararVer(onay ? Izin.Durum.ONAYLANDI : Izin.Durum.REDDEDILDI);
    }

    Randevu saatAc(String kod, LocalDate tarih, int saat) {
        Ogretmen ogretmen = oturum.ogretmen(kod);
        isGunu(tarih);
        gerekli(ogretmen.vardiya().gorusmeyeUygun(saat), "Saat vardiya dışında.");
        gerekli(tarih.atTime(saat, 0).isAfter(LocalDateTime.now()), "Bu saat geçmiş.");
        gerekli(!plan.izinli(kod, tarih), "Öğretmen o gün izinli.");
        gerekli(okul.dersler.stream().noneMatch(d -> d.ogretmen().equals(kod)
                && d.gun() == tarih.getDayOfWeek() && d.saat() == saat), "Öğretmenin dersi var.");
        gerekli(okul.randevular.stream().noneMatch(r -> r.ogretmen().equals(kod)
                && r.tarih().equals(tarih) && r.saat() == saat), "Bu saat zaten açık.");
        Randevu kayit = new Randevu(kod, tarih, saat);
        okul.randevular.add(kayit);
        return kayit;
    }

    boolean uygun(Randevu r, Ogrenci ogrenci) {
        if (!r.bos() || plan.izinli(r.ogretmen(), r.tarih())
                || !r.tarih().atTime(r.saat(), 0).isAfter(LocalDateTime.now())) return false;
        boolean kendiOgretmeni = okul.dersler.stream().anyMatch(d -> d.sube() == ogrenci.sube()
                && d.ogretmen().equals(r.ogretmen()));
        boolean dersiVar = okul.dersler.stream().anyMatch(d -> d.sube() == ogrenci.sube()
                && d.gun() == r.tarih().getDayOfWeek() && d.saat() == r.saat());
        return kendiOgretmeni && !dersiVar && okul.randevular.stream().noneMatch(a ->
                ogrenci.kod().equals(a.ogrenci()) && a.tarih().equals(r.tarih()) && a.saat() == r.saat());
    }

    void ayir(Randevu r, String kod) {
        Ogrenci ogrenci = oturum.ogrenci(kod);
        gerekli(okul.randevular.contains(r) && uygun(r, ogrenci), "Randevu uygun değil.");
        r.ayir(kod);
    }

    void iptal(Randevu r) {
        if (oturum.aile()) {
            gerekli(!r.bos(), "Boş randevu.");
            oturum.ogrenci(r.ogrenci());
        } else oturum.ogretmen(r.ogretmen());
        r.iptal();
    }

    void saatKapat(Randevu r) {
        oturum.ogretmen(r.ogretmen());
        gerekli(r.bos(), "Önce randevuyu iptal edin.");
        okul.randevular.remove(r);
    }
}
