package okul;

import java.io.IOException;
import java.util.*;
import java.time.YearMonth;

final class AnaMenu {
    private final Okul okul;
    private final Oturum oturum;
    private final Girdi girdi;
    private final VeriDosyasi dosya;
    private final KayitMenusu kayit;
    private final TakvimMenusu takvim;
    private final MaliMenu mali;
    private final OgrenciMenusu sosyal;
    private final Map<String, Runnable> islemler = new LinkedHashMap<>();

    AnaMenu(Okul okul, Oturum oturum, Girdi girdi, VeriDosyasi dosya) {
        this.okul = okul;
        this.oturum = oturum;
        this.girdi = girdi;
        this.dosya = dosya;
        kayit = new KayitMenusu(okul, oturum, girdi);
        takvim = new TakvimMenusu(okul, oturum, girdi);
        mali = new MaliMenu(okul, oturum, girdi);
        sosyal = new OgrenciMenusu(okul, oturum, girdi);
        menuOlustur();
    }

    private void menuOlustur() {
        if (oturum.yonetim()) {
            islemler.put("Kişiler ve kayıt", kayit::menu);
            islemler.put("Ders programı ve vardiyalar", takvim::dersler);
            islemler.put("Öğretmen izinleri", takvim::izinler);
            islemler.put("Randevular", takvim::randevular);
        } else if (oturum.aile() || oturum.rol() == Rol.OGRETMEN) {
            islemler.put("Ders programı", takvim::dersler);
            islemler.put("Randevular", takvim::randevular);
            if (!oturum.aile()) islemler.put("İzinlerim", takvim::izinler);
        }
        if (oturum.mali() || oturum.aile()) islemler.put("Okul ödemeleri", mali::odemeler);
        if (oturum.mali() || oturum.kisi() instanceof Maasli) islemler.put("Maaş bilgileri", mali::maaslar);
        if (oturum.mali() || oturum.rol() == Rol.KANTINCI) islemler.put("Kantin geliri", mali::kantin);
        if (oturum.yonetim() || oturum.aile() || oturum.rol() == Rol.OGRETMEN) {
            islemler.put("Kulüpler ve etkinlikler", sosyal::kulupler);
            islemler.put("Deneme ve ayın öğrencileri", sosyal::deneme);
        }
        islemler.put("Şifremi değiştir", kayit::sifrem);
    }

    void calistir() throws IOException {
        while (true) {
            try {
                System.out.println("\n==============================================================");
                System.out.println("  " + oturum.kisi().ad() + "   /   " + oturum.rol());
                if (oturum.yonetim()) kayit.ihtiyac();
                if (oturum.aile()) {
                    Ogrenci o = oturum.ogrenci(kayit.bagliKod());
                    System.out.printf("  %s   /   Şube %d   /   Kalan %s%n", o.ad(), o.sube(), Para.yaz(o.borc()));
                }
                if (oturum.kisi() instanceof Ogretmen o)
                    System.out.println("  " + o.brans() + "   /   " + o.vardiya() + "   /   Haftada 5 ders");
                if (oturum.yonetim() || oturum.aile() || oturum.rol() == Rol.OGRETMEN)
                    sosyal.ilkUc(YearMonth.now());
                System.out.println("--------------------------------------------------------------");
                int i = 0;
                for (String ad : islemler.keySet()) System.out.printf("  %2d  %s%n", ++i, ad);
                System.out.println("   0  Oturumu kapat");
                int secim = girdi.sayi("Seçim", 0, i);
                if (secim == 0) return;
                String ad = List.copyOf(islemler.keySet()).get(secim - 1);
                System.out.println("\n  " + ad.toUpperCase(Locale.forLanguageTag("tr-TR")) + "\n");
                islemler.get(ad).run();
                dosya.kaydet(okul);
                girdi.oku("Ana menü için Enter");
            } catch (OkulHatasi e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }
}
