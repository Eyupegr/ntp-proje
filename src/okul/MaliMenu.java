package okul;

import java.math.BigDecimal;

final class MaliMenu extends MenuTemeli {
    private final MaliIsler servis;

    MaliMenu(Okul okul, Oturum oturum, Girdi girdi) {
        super(okul, oturum, girdi);
        servis = new MaliIsler(okul, oturum);
    }

    void maaslar() {
        if (!oturum.mali()) {
            Maasli calisan = (Maasli) oturum.kisi();
            System.out.println("  Aylık maaşınız  " + Para.yaz(calisan.maas()));
            return;
        }
        BigDecimal toplam = BigDecimal.ZERO;
        for (Calisan c : okul.liste(Calisan.class)) {
            System.out.printf("  %-22s %-21s %16s%n", c.ad(), c.rol(), Para.yaz(c.maas()));
            toplam = toplam.add(c.maas());
        }
        System.out.println("  Aylık toplam  " + Para.yaz(toplam));
        if (oturum.rektor() && girdi.onay("Maaş değiştirilsin mi?")) {
            Calisan calisan = kisiSec(Calisan.class);
            servis.maasAta(calisan.kod(), girdi.para("Yeni maaş"));
            System.out.println("  Yeni maaş  " + Para.yaz(calisan.maas()));
        }
    }

    private void hesap(Ogrenci o) {
        System.out.println("  " + o.ad());
        System.out.println("  Okul ücreti  " + Para.yaz(o.ucret()) + "    Ödenen  " + Para.yaz(o.odenen())
                + "    Kalan  " + Para.yaz(o.borc()));
    }

    void odemeler() {
        Ogrenci o = oturum.ogrenci(ogrenciKodu());
        hesap(o);
        System.out.println("  0  Dön    1  Ödeme kaydet" + (oturum.mali() ? "    2  Hesabı düzenle" : ""));
        int secim = girdi.sayi("Seçim", 0, oturum.mali() ? 2 : 1);
        if (secim == 0) return;
        if (secim == 1) {
            OkulHatasi.gerekli(o.borc().signum() > 0, "Borç bulunmuyor.");
            System.out.println("  Eğitim amaçlı yerel kayıt. Gerçek para transferi yapılmaz.");
            BigDecimal tutar = girdi.para("Ödeme");
            if (!girdi.onay(Para.yaz(tutar) + " ödeme kaydedilsin mi?")) return;
            servis.ode(o.kod(), tutar);
        } else {
            servis.hesapDuzenle(o.kod(), girdi.para("Toplam okul ücreti"), girdi.para("Bugüne kadar ödenen"));
        }
        hesap(o);
    }

    private void gelirYaz(KantinGeliri g) {
        System.out.printf("  %s  %-15s  Gelir %s   Okul (%%30) %s   Kalan %s%n", g.ay(), okul.bul(g.kantinci()).ad(),
                Para.yaz(g.gelir()), Para.yaz(g.okulPayi()), Para.yaz(g.kalan()));
    }

    void kantin() {
        okul.gelirler.stream().filter(g -> oturum.mali() || g.kantinci().equals(oturum.kod()))
                .forEach(this::gelirYaz);
        if (girdi.onay("Aylık geliri gir veya güncelle?")) {
            String kod = oturum.mali() ? kisiSec(Kantinci.class).kod() : oturum.kod();
            gelirYaz(servis.gelirGir(kod, girdi.ay(), girdi.para("Ayın toplam geliri")));
        }
    }
}
