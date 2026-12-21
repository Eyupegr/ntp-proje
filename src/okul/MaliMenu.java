package okul;

import java.math.BigDecimal;
import java.util.ArrayList;

class MaliMenu extends AnaMenu {
    private MaliIsler servis;

    MaliMenu(Okul okul, Oturum oturum, Girdi girdi) {
        super(okul, oturum, girdi);
        servis = new MaliIsler(okul, oturum);
    }

    void maaslar() {
        if (!oturum.mali()) {
            Maasli calisan = (Maasli) oturum.kisi();
            System.out.println("Aylık maaşınız " + Para.yaz(calisan.maas()));
            return;
        }
        ArrayList<Calisan> liste = okul.calisanlar();
        BigDecimal toplam = BigDecimal.ZERO;
        int sira = 1;
        for (Calisan c : liste) {
            System.out.println(sira + " - " + c.ad() + " (" + c.rol() + ") " + Para.yaz(c.maas()));
            toplam = toplam.add(c.maas());
            sira++;
        }
        System.out.println("Aylık toplam " + Para.yaz(toplam));
        if (oturum.rektor() && girdi.onay("Maaş değiştirilsin mi?")) {
            Calisan calisan = liste.get(girdi.sira(liste.size()));
            servis.maasAta(calisan.kod(), girdi.para("Yeni maaş"));
            System.out.println("Yeni maaş " + Para.yaz(calisan.maas()));
        }
    }

    private void hesap(Ogrenci o) {
        System.out.println(o.ad());
        System.out.println("Okul ücreti " + Para.yaz(o.ucret()));
        System.out.println("Ödenen " + Para.yaz(o.odenen()));
        System.out.println("Kalan " + Para.yaz(o.borc()));
    }

    void odemeler() {
        Ogrenci ogrenci = oturum.ogrenci(ogrenciKodu());
        hesap(ogrenci);
        System.out.println("0 - Dön");
        System.out.println("1 - Ödeme kaydet");
        int son = 1;
        if (oturum.mali()) {
            System.out.println("2 - Hesabı düzenle");
            son = 2;
        }
        int secim = girdi.sayi("Seçim", 0, son);
        switch (secim) {
            case 0:
                return;
            case 1:
                if (ogrenci.borc().signum() == 0) {
                    System.out.println("Borç bulunmuyor.");
                    return;
                }
                BigDecimal tutar = girdi.tutarOku("Ödeme Tutarını Giriniz: ");
                if (girdi.onay(Para.yaz(tutar) + " ödeme kaydedilsin mi?")) {
                    servis.ode(ogrenci.kod(), tutar);
                }
                break;
            case 2:
                BigDecimal ucret = girdi.para("Toplam okul ücreti");
                BigDecimal odenen = girdi.para("Bugüne kadar ödenen");
                servis.hesapDuzenle(ogrenci.kod(), ucret, odenen);
                break;
        }
        hesap(ogrenci);
    }

    private void gelirYaz(KantinGeliri gelir) {
        System.out.println(gelir.ay() + " - " + okul.bul(gelir.kantinci()).ad());
        System.out.println("Gelir " + Para.yaz(gelir.gelir()));
        System.out.println("Okul payı (%30) " + Para.yaz(gelir.okulPayi()));
        System.out.println("Kalan " + Para.yaz(gelir.kalan()));
    }

    void kantin() {
        for (KantinGeliri gelir : okul.gelirler) {
            if (oturum.mali() || gelir.kantinci().equals(oturum.kod())) {
                gelirYaz(gelir);
            }
        }
        if (girdi.onay("Aylık geliri gir veya güncelle?")) {
            String kod = oturum.kod();
            if (oturum.mali()) {
                kod = kisiSec(okul.kisiler(Rol.KANTINCI)).kod();
            }
            KantinGeliri kayit = servis.gelirGir(kod, girdi.ay(), girdi.para("Ayın toplam geliri"));
            gelirYaz(kayit);
        }
    }
}
