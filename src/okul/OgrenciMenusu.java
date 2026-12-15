package okul;

import java.math.BigDecimal;
import java.time.YearMonth;

final class OgrenciMenusu extends MenuTemeli {
    private final OgrenciIsleri servis;

    OgrenciMenusu(Okul okul, Oturum oturum, Girdi girdi) {
        super(okul, oturum, girdi);
        servis = new OgrenciIsleri(okul, oturum);
    }

    private String etkinlikYaz(Etkinlik e) { return Girdi.tarihYaz(e.tarih()) + "  " + e.ad(); }

    private void listele() {
        System.out.println("  Etkinlik başına  " + Para.yaz(okul.etkinlikBedeli()));
        BigDecimal toplam = BigDecimal.ZERO;
        for (Kulup k : okul.kulupler) {
            BigDecimal pay = k.butce(okul.etkinlikBedeli());
            toplam = toplam.add(pay);
            System.out.printf("  %-20s %d üye   %d etkinlik   %s  %s%n", k.ad(), k.uyeler().size(),
                    k.etkinlikler().size(), Para.yaz(pay), k.uyeler().contains(bagliKod()) ? "Üyesiniz" : "");
            k.etkinlikler().forEach(e -> System.out.println("     " + etkinlikYaz(e)));
        }
        System.out.println("  Toplam kulüp bütçesi  " + Para.yaz(toplam));
    }

    private Kulup sec() { return girdi.sec("Kulüp", okul.kulupler, Kulup::ad); }

    void kulupler() {
        listele();
        if (!oturum.aile() && !oturum.yonetim()) return;
        System.out.println("  0  Dön    1  Üyelik işlemleri");
        if (oturum.yonetim()) {
            System.out.println("  2  Kulüp aç    3  Etkinlik ekle    4  Etkinlik kaldır    5  Üyeleri gör");
            if (oturum.mali()) System.out.println("  6  Etkinlik başına bütçeyi ayarla");
        }
        switch (girdi.sayi("Seçim", 0, oturum.mali() ? 6 : oturum.yonetim() ? 5 : 1)) {
            case 0 -> { return; }
            case 1 -> servis.uyelik(sec(), ogrenciKodu(), girdi.sayi("1 Katıl, 2 Ayrıl", 1, 2) == 1);
            case 2 -> servis.kulupAc(girdi.metin("Kulüp adı"));
            case 3 -> servis.etkinlikEkle(sec(), new Etkinlik(girdi.metin("Etkinlik adı"), girdi.tarih()));
            case 4 -> {
                Kulup k = sec();
                servis.etkinlikSil(k, girdi.sec("Etkinlik", k.etkinlikler(), this::etkinlikYaz));
            }
            case 5 -> {
                sec().uyeler().forEach(k -> System.out.println("  " + okul.bul(k)));
                return;
            }
            case 6 -> servis.butceAyarla(girdi.para("Etkinlik başına"));
        }
        listele();
    }

    void ilkUc(YearMonth ay) {
        DenemeSinavi sinav = okul.sinavlar.get(ay);
        if (sinav == null || sinav.ayinOgrencileri().isEmpty()) return;
        System.out.println("  Ayın öğrencileri  /  " + ay);
        int sira = 0;
        for (String kod : sinav.ayinOgrencileri())
            System.out.printf("  %d. %s (%d) ", ++sira, okul.bul(kod).ad(), sinav.puan(kod));
        System.out.println();
    }

    void deneme() {
        System.out.println("  Kayıtlı aylar  " + okul.sinavlar.keySet());
        YearMonth ay = girdi.ay();
        DenemeSinavi sinav = okul.sinavlar.get(ay);
        if (sinav == null || sinav.siralama().isEmpty()) System.out.println("  Henüz puan girilmemiş.");
        else {
            ilkUc(ay);
            if (oturum.aile()) {
                Integer puan = sinav.puan(bagliKod());
                System.out.println(puan == null ? "  Kayıtlı puanınız yok." : "  Puanınız  " + puan);
            }
            if (oturum.yonetim()) {
                for (String kod : sinav.siralama())
                    System.out.printf("  %-22s %3d%n", okul.bul(kod).ad(), sinav.puan(kod));
            }
        }
        if (!oturum.yonetim()) return;
        int islem = girdi.sayi("0 Dön, 1 Puan gir veya güncelle, 2 Puan sil", 0, 2);
        if (islem == 0) return;
        String kod = ogrenciKodu();
        if (islem == 1) servis.puanGir(ay, kod, girdi.sayi("Deneme puanı", 0, 100));
        else servis.puanSil(ay, kod);
        ilkUc(ay);
    }
}
