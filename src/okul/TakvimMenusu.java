package okul;

import java.time.*;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

import static okul.Girdi.tarihYaz;

final class TakvimMenusu extends MenuTemeli {
    private final DersPlani plan;
    private final TakvimServisi servis;

    TakvimMenusu(Okul okul, Oturum oturum, Girdi girdi) {
        super(okul, oturum, girdi);
        plan = new DersPlani(okul);
        servis = new TakvimServisi(okul, oturum);
    }

    void dersler() {
        int secim = 1;
        if (oturum.yonetim()) {
            System.out.println("  1  Tüm dersler     2  Öğretmen programı    3  Öğrenci programı");
            System.out.println("  4  Vardiya değiştir    5  Ders saatini değiştir");
            secim = girdi.sayi("Seçim", 1, 5);
        }
        List<Ders> dersler;
        if (oturum.yonetim() && secim == 1) {
            dersler = plan.sirala(okul.dersler);
        } else {
            String kod = oturum.yonetim() ? (secim == 3 ? ogrenciKodu() : ogretmenKodu()) : bagliKod();
            if (secim == 4) plan.vardiyaAta(oturum, kod, vardiyaSec());
            if (secim == 5) {
                DayOfWeek gun = DayOfWeek.of(girdi.sayi("Gün (1 Pazartesi – 5 Cuma)", 1, 5));
                plan.tasi(oturum, kod, gun, girdi.sayi("Yeni saat (8–17)", 8, 17));
            }
            dersler = plan.program(oturum, kod);
        }
        if (dersler.isEmpty()) {
            System.out.println("  Atanmış öğretmen yok. Öğretmen kaydından sonra program otomatik oluşur.");
            return;
        }
        LocalDate pazartesi = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        if (secim != 4 && secim != 5) {
            int hafta = girdi.sayi("Hafta (0 bu hafta, 1 gelecek hafta, 2–52 ilerisi)", 0, 52);
            pazartesi = pazartesi.plusWeeks(hafta);
        }
        System.out.println("  " + tarihYaz(pazartesi) + " – " + tarihYaz(pazartesi.plusDays(4)));
        System.out.printf("  %-11s %-6s %-6s %-18s %-21s %s%n", "Gün", "Saat", "Şube", "Ders", "Öğretmen", "Durum");
        for (Ders d : dersler) {
            LocalDate gun = pazartesi.plusDays(d.gun().getValue() - 1);
            Ogretmen o = okul.bul(d.ogretmen(), Ogretmen.class);
            System.out.printf("  %-11s %02d.00  %-6d %-18s %-21s %s%n",
                    d.gun().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("tr-TR")),
                    d.saat(), d.sube(), o.brans(), o.ad(), plan.izinli(o.kod(), gun) ? "İzinli" : "Planlı");
        }
    }

    private String izinYaz(Izin i) {
        return "%s  %-20s %-12s %s".formatted(tarihYaz(i.tarih()), okul.bul(i.ogretmen()).ad(),
                switch (i.durum()) {
                    case BEKLIYOR -> "Bekliyor";
                    case ONAYLANDI -> "Onaylandı";
                    case REDDEDILDI -> "Reddedildi";
                }, i.mazeret());
    }

    void izinler() {
        List<Izin> kayitlar = okul.izinler.stream()
                .filter(i -> oturum.yonetim() || i.ogretmen().equals(oturum.kod())).toList();
        if (kayitlar.isEmpty()) System.out.println("  İzin kaydı yok.");
        else kayitlar.forEach(i -> System.out.println("  " + izinYaz(i)));
        System.out.println("  0  Dön    1  İzin talebi oluştur" + (oturum.yonetim() ? "    2  Karar ver" : ""));
        switch (girdi.sayi("Seçim", 0, oturum.yonetim() ? 2 : 1)) {
            case 1 -> {
                servis.izinIste(ogretmenKodu(), girdi.tarih(), girdi.metin("Mazeret"));
                System.out.println("  Talep yönetim onayına gönderildi.");
            }
            case 2 -> {
                Izin izin = girdi.sec("İzin", kayitlar, this::izinYaz);
                servis.kararVer(izin, girdi.sayi("1 Onayla, 2 Reddet", 1, 2) == 1);
                System.out.println("  " + izinYaz(izin));
            }
        }
    }

    private String randevuYaz(Randevu r) {
        String durum = r.bos() ? "Müsait" : okul.bul(r.ogrenci()).ad();
        if (plan.izinli(r.ogretmen(), r.tarih())) durum = "İzinli";
        return "%s  %02d.00   %-22s %s".formatted(tarihYaz(r.tarih()), r.saat(),
                okul.bul(r.ogretmen()).ad(), durum);
    }

    void randevular() {
        var liste = okul.randevular.stream().filter(r -> oturum.yonetim()
                        || r.ogretmen().equals(oturum.kod()) || bagliKod().equals(r.ogrenci()))
                .sorted(Comparator.comparing(Randevu::tarih).thenComparingInt(Randevu::saat)).toList();
        if (liste.isEmpty()) System.out.println("  Randevu kaydınız yok.");
        liste.forEach(r -> System.out.println("  " + randevuYaz(r)));
        System.out.println("  0  Dön    1  Randevu iptal et");
        if (oturum.aile()) System.out.println("  2  Uygun saatleri gör ve randevu al");
        else System.out.println("  2  Saat aç    3  Boş saati kapat" + (oturum.yonetim() ? "    4  Randevu al" : ""));
        int secim = girdi.sayi("Seçim", 0, oturum.aile() ? 2 : oturum.yonetim() ? 4 : 3);
        if (secim == 0) return;
        if (secim == 1) {
            Randevu r = girdi.sec("İptal edilecek randevu", liste.stream().filter(a -> !a.bos()).toList(),
                    this::randevuYaz);
            servis.iptal(r);
            System.out.println("  Randevu iptal edildi.");
        } else if (secim == 3) {
            servis.saatKapat(girdi.sec("Kapatılacak saat", liste.stream().filter(Randevu::bos).toList(),
                    this::randevuYaz));
            System.out.println("  Saat kapatıldı.");
        } else if (oturum.aile() || secim == 4) {
            Ogrenci o = oturum.ogrenci(ogrenciKodu());
            var uygun = okul.randevular.stream().filter(r -> servis.uygun(r, o))
                    .sorted(Comparator.comparing(Randevu::tarih).thenComparingInt(Randevu::saat)).toList();
            Randevu r = girdi.sec("Randevu", uygun, this::randevuYaz);
            servis.ayir(r, o.kod());
            System.out.println("  Randevu alındı. " + randevuYaz(r));
        } else {
            String kod = ogretmenKodu();
            System.out.println("  " + oturum.ogretmen(kod).vardiya());
            Randevu r = servis.saatAc(kod, girdi.tarih(), girdi.sayi("Tam saat (vardiya bitişi dahil)", 8, 18));
            System.out.println("  Saat açıldı. " + randevuYaz(r));
        }
    }
}
