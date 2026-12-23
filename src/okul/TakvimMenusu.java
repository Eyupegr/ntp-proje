package okul;

import meslekler.Ogretmen;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

class TakvimMenusu extends AnaMenu {
    private static final String[] GUNLER = {"Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma"};
    private DersPlani plan;
    private TakvimServisi servis;

    TakvimMenusu(Okul okul, Oturum oturum, Girdi girdi) {
        super(okul, oturum, girdi);
        plan = new DersPlani(okul);
        servis = new TakvimServisi(okul, oturum);
    }

    void dersler() {
        if (!oturum.yonetim()) {
            programYaz(plan.program(oturum, bagliKod()), haftaSec());
            return;
        }
        System.out.println("1 - Tüm dersler");
        System.out.println("2 - Öğretmen programı");
        System.out.println("3 - Öğrenci programı");
        System.out.println("4 - Vardiya değiştir");
        System.out.println("5 - Ders saatini değiştir");
        int secim = girdi.sayi("Seçim", 1, 5);
        String kod;
        switch (secim) {
            case 1:
                programYaz(plan.sirala(okul.dersler), haftaSec());
                break;
            case 2:
                programYaz(plan.program(oturum, ogretmenKodu()), haftaSec());
                break;
            case 3:
                programYaz(plan.program(oturum, ogrenciKodu()), haftaSec());
                break;
            case 4:
                kod = ogretmenKodu();
                plan.vardiyaAta(oturum, kod, vardiyaSec());
                programYaz(plan.program(oturum, kod), 0);
                break;
            case 5:
                kod = ogretmenKodu();
                int gun = girdi.sayi("Gün (1 Pazartesi - 5 Cuma)", 1, 5);
                int saat = girdi.sayi("Yeni saat (8-17)", 8, 17);
                plan.tasi(oturum, kod, DayOfWeek.of(gun), saat);
                programYaz(plan.program(oturum, kod), 0);
                break;
        }
    }

    private int haftaSec() {
        return girdi.sayi("Hafta (0 bu hafta, 1 gelecek hafta, 2-52 ilerisi)", 0, 52);
    }

    private void programYaz(List<Ders> dersler, int hafta) {
        if (dersler.isEmpty()) {
            System.out.println("Atanmış öğretmen yok.");
            return;
        }
        LocalDate pazartesi = LocalDate.now().with(DayOfWeek.MONDAY).plusWeeks(hafta);
        System.out.println(Girdi.tarihYaz(pazartesi) + " - " + Girdi.tarihYaz(pazartesi.plusDays(4)));
        System.out.printf("%-11s %-7s %-5s %-36s %-20s %s%n", "Gün", "Saat", "Şube", "Ders", "Öğretmen", "Durum");
        for (Ders ders : dersler) {
            int gun = ders.gun().getValue() - 1;
            Ogretmen ogretmen = okul.ogretmen(ders.ogretmen());
            String durum = "Planlı";
            if (plan.izinli(ogretmen.kod(), pazartesi.plusDays(gun))) {
                durum = "İzinli";
            }
            System.out.printf("%-11s %02d.00   %-5d %-36s %-20s %s%n", GUNLER[gun], ders.saat(),
                    ders.sube(), ogretmen.brans(), ogretmen.ad(), durum);
        }
    }

    private String izinYaz(Izin izin) {
        String durum = "Bekliyor";
        switch (izin.durum()) {
            case ONAYLANDI:
                durum = "Onaylandı";
                break;
            case REDDEDILDI:
                durum = "Reddedildi";
                break;
        }
        return Girdi.tarihYaz(izin.tarih()) + " - " + okul.bul(izin.ogretmen()).ad()
                + " - " + durum + " - " + izin.mazeret();
    }

    void izinler() {
        ArrayList<Izin> liste = new ArrayList<>();
        for (Izin izin : okul.izinler) {
            if (oturum.yonetim() || izin.ogretmen().equals(oturum.kod())) {
                liste.add(izin);
                System.out.println(liste.size() + " - " + izinYaz(izin));
            }
        }
        if (liste.isEmpty()) {
            System.out.println("İzin kaydı yok.");
        }
        System.out.println("0 - Dön");
        System.out.println("1 - İzin talebi oluştur");
        int son = 1;
        if (oturum.yonetim()) {
            System.out.println("2 - Karar ver");
            son = 2;
        }
        int secim = girdi.sayi("Seçim", 0, son);
        switch (secim) {
            case 1:
                String kod = ogretmenKodu();
                LocalDate tarih = girdi.tarih();
                servis.izinIste(kod, tarih, girdi.metin("Mazeret"));
                System.out.println("Talep yönetim onayına gönderildi.");
                break;
            case 2:
                System.out.println("İzin numarasını seçin.");
                Izin izin = liste.get(girdi.sira(liste.size()));
                int karar = girdi.sayi("1 - Onayla, 2 - Reddet", 1, 2);
                servis.kararVer(izin, karar == 1);
                System.out.println(izinYaz(izin));
                break;
        }
    }

    private String randevuYaz(Randevu r) {
        String durum = "Müsait";
        if (!r.bos()) {
            durum = okul.bul(r.ogrenci()).ad();
        }
        if (plan.izinli(r.ogretmen(), r.tarih())) {
            durum = "İzinli";
        }
        String gun = GUNLER[r.tarih().getDayOfWeek().getValue() - 1];
        return gun + " " + Girdi.tarihYaz(r.tarih()) + String.format(" %02d.00 - ", r.saat())
                + okul.bul(r.ogretmen()).ad() + " - " + durum;
    }

    private void gunleriYaz(List<Randevu> liste) {
        int[] adet = new int[5];
        for (Randevu r : liste) {
            int gun = r.tarih().getDayOfWeek().getValue();
            adet[gun - 1]++;
        }
        for (int i = 0; i < GUNLER.length; i++) {
            String satir = (i + 1) + " - " + GUNLER[i];
            if (!liste.isEmpty()) {
                satir += " (" + adet[i] + " kayıt)";
            }
            System.out.println(satir);
        }
    }

    private Randevu randevuSec(List<Randevu> liste) {
        if (liste.isEmpty()) {
            throw new OkulHatasi("Seçilebilecek randevu yok.");
        }
        gunleriYaz(liste);
        List<Randevu> gunluk = new ArrayList<>();
        while (gunluk.isEmpty()) {
            int gun = girdi.sayi("Gün", 1, 5);
            for (Randevu r : liste) {
                if (r.tarih().getDayOfWeek().getValue() == gun) {
                    gunluk.add(r);
                    System.out.println(randevuYaz(r));
                }
            }
            if (gunluk.isEmpty()) {
                System.out.println("O gün için kayıt yok. Başka bir gün seçin veya / ile dönün.");
            }
        }

        List<Randevu> eslesenler = new ArrayList<>();
        while (eslesenler.isEmpty()) {
            int saat = girdi.sayi("Saat (örneğin 11.00 için 11)", 8, 18);
            for (Randevu r : gunluk) {
                if (r.saat() == saat) {
                    eslesenler.add(r);
                }
            }
            if (eslesenler.isEmpty()) {
                System.out.println("Listede görünen saatlerden birini girin veya / ile dönün.");
            }
        }
        if (eslesenler.size() == 1) {
            return eslesenler.get(0);
        }
        // Aynı saat farklı haftalarda veya farklı öğretmenlerde bulunabilir.
        System.out.println("Tarih ve öğretmen seçin.");
        for (int i = 0; i < eslesenler.size(); i++) {
            System.out.println((i + 1) + " - " + randevuYaz(eslesenler.get(i)));
        }
        return eslesenler.get(girdi.sira(eslesenler.size()));
    }

    // Randevuları tarih ve saat sırasıyla göster.
    private List<Randevu> siraliRandevular() {
        List<Randevu> liste = new ArrayList<>();
        for (Randevu yeni : okul.randevular) {
            int sira = 0;
            for (Randevu eski : liste) {
                if (yeni.tarih().isBefore(eski.tarih())) {
                    break;
                }
                if (yeni.tarih().equals(eski.tarih()) && yeni.saat() < eski.saat()) {
                    break;
                }
                sira++;
            }
            liste.add(sira, yeni);
        }
        return liste;
    }

    private void randevuAl() {
        Ogrenci ogrenci = oturum.ogrenci(ogrenciKodu());
        ArrayList<Randevu> uygun = new ArrayList<>();
        for (Randevu r : siraliRandevular()) {
            if (servis.uygun(r, ogrenci)) {
                uygun.add(r);
            }
        }
        Randevu secilen = randevuSec(uygun);
        servis.ayir(secilen, ogrenci.kod());
        System.out.println("Randevu alındı. " + randevuYaz(secilen));
    }

    private void saatAc() {
        String kod = ogretmenKodu();
        System.out.println(okul.ogretmen(kod).vardiya());
        System.out.println("Seçilen gün ve saatin en yakın gelecek tarihi kullanılır.");
        System.out.println("0 - Belirli bir hafta seç");
        gunleriYaz(List.of());
        int gun = girdi.sayi("Gün", 0, 5);
        boolean haftaSecildi = gun == 0;
        int hafta = 0;
        if (haftaSecildi) {
            hafta = haftaSec();
            gun = girdi.sayi("Gün", 1, 5);
        }
        int saat = girdi.sayi("Tam saat (vardiya bitişi dahil)", 8, 18);
        LocalDate tarih = LocalDate.now().with(DayOfWeek.of(gun)).plusWeeks(hafta);
        if (!haftaSecildi && !tarih.atTime(saat, 0).isAfter(LocalDateTime.now())) {
            tarih = tarih.plusWeeks(1);
        }
        Randevu yeni = servis.saatAc(kod, tarih, saat);
        System.out.println("Saat açıldı. " + randevuYaz(yeni));
    }

    void randevular() {
        ArrayList<Randevu> bos = new ArrayList<>();
        ArrayList<Randevu> dolu = new ArrayList<>();
        for (Randevu r : siraliRandevular()) {
            if (oturum.yonetim() || r.ogretmen().equals(oturum.kod()) || bagliKod().equals(r.ogrenci())) {
                System.out.println(randevuYaz(r));
                if (r.bos()) {
                    bos.add(r);
                } else {
                    dolu.add(r);
                }
            }
        }
        if (bos.isEmpty() && dolu.isEmpty()) {
            System.out.println("Randevu kaydınız yok.");
        }
        System.out.println("0 - Dön");
        System.out.println("1 - Randevu iptal et");
        int son = 2;
        if (oturum.aile()) {
            System.out.println("2 - Uygun saatleri gör ve randevu al");
        } else {
            System.out.println("2 - Saat aç");
            System.out.println("3 - Boş saati kapat");
            son = 3;
        }
        if (oturum.yonetim()) {
            System.out.println("4 - Randevu al");
            son = 4;
        }
        int secim = girdi.sayi("Seçim", 0, son);
        switch (secim) {
            case 1:
                servis.iptal(randevuSec(dolu));
                System.out.println("Randevu iptal edildi.");
                break;
            case 2:
                if (oturum.aile()) {
                    randevuAl();
                } else {
                    saatAc();
                }
                break;
            case 3:
                servis.saatKapat(randevuSec(bos));
                System.out.println("Saat kapatıldı.");
                break;
            case 4:
                randevuAl();
                break;
        }
    }
}
