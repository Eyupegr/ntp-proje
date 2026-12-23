package okul;

import meslekler.Ogretmen;

import java.io.IOException;
import java.util.List;

class AnaMenu {
    protected Okul okul;
    protected Oturum oturum;
    protected Girdi girdi;

    AnaMenu(Okul okul, Oturum oturum, Girdi girdi) {
        this.okul = okul;
        this.oturum = oturum;
        this.girdi = girdi;
    }

    void calistir(VeriDosyasi dosya) throws IOException {
        while (true) {
            try {
                System.out.println("\n--- ANA MENÜ ---");
                System.out.println(oturum.kisi().ad() + " - " + oturum.rol());
                int secim;
                if (oturum.yonetim()) {
                    secim = yonetimMenusu();
                } else if (oturum.aile()) {
                    secim = aileMenusu();
                } else if (oturum.rol() == Rol.OGRETMEN) {
                    secim = ogretmenMenusu();
                } else {
                    secim = calisanMenusu();
                }

                if (secim == 0) {
                    return;
                }
                dosya.kaydet(okul);
                girdi.oku("Ana menü için Enter");
            } catch (OkulHatasi hata) {
                System.out.println(hata.getMessage());
            }
        }
    }

    private int secimAl(int son) {
        System.out.println("0 - Oturumu kapat");
        return girdi.sayi("Seçim", 0, son);
    }

    private int yonetimMenusu() {
        KayitMenusu kayit = new KayitMenusu(okul, oturum, girdi);
        TakvimMenusu takvim = new TakvimMenusu(okul, oturum, girdi);
        MaliMenu mali = new MaliMenu(okul, oturum, girdi);
        kayit.ihtiyac();
        System.out.println("1 - Kişiler ve kayıt");
        System.out.println("2 - Ders programı ve vardiyalar");
        System.out.println("3 - Öğretmen izinleri");
        System.out.println("4 - Randevular");
        System.out.println("5 - Maaş bilgileri");
        System.out.println("6 - Şifremi değiştir");
        int son = 6;
        if (oturum.mali()) {
            System.out.println("7 - Okul ödemeleri");
            System.out.println("8 - Kantin geliri");
            son = 8;
        }
        int secim = secimAl(son);
        switch (secim) {
            case 1:
                kayit.menu();
                break;
            case 2:
                takvim.dersler();
                break;
            case 3:
                takvim.izinler();
                break;
            case 4:
                takvim.randevular();
                break;
            case 5:
                mali.maaslar();
                break;
            case 6:
                kayit.sifrem();
                break;
            case 7:
                mali.odemeler();
                break;
            case 8:
                mali.kantin();
                break;
        }
        return secim;
    }

    private int aileMenusu() {
        Ogrenci ogrenci = oturum.ogrenci(bagliKod());
        System.out.println(ogrenci.ad() + " - Şube " + ogrenci.sube() + " - Kalan borç " + Para.yaz(ogrenci.borc()));
        System.out.println("1 - Ders programı");
        System.out.println("2 - Randevular");
        System.out.println("3 - Okul ödemeleri");
        System.out.println("4 - Şifremi değiştir");
        int secim = secimAl(4);
        switch (secim) {
            case 1:
                new TakvimMenusu(okul, oturum, girdi).dersler();
                break;
            case 2:
                new TakvimMenusu(okul, oturum, girdi).randevular();
                break;
            case 3:
                new MaliMenu(okul, oturum, girdi).odemeler();
                break;
            case 4:
                new KayitMenusu(okul, oturum, girdi).sifrem();
                break;
        }
        return secim;
    }

    private int ogretmenMenusu() {
        TakvimMenusu takvim = new TakvimMenusu(okul, oturum, girdi);
        Ogretmen ogretmen = okul.ogretmen(oturum.kod());
        System.out.println(ogretmen.brans() + " - " + ogretmen.vardiya() + " - Haftada 5 ders");
        System.out.println("1 - Ders programı");
        System.out.println("2 - Randevular");
        System.out.println("3 - İzinlerim");
        System.out.println("4 - Maaş bilgileri");
        System.out.println("5 - Şifremi değiştir");
        int secim = secimAl(5);
        switch (secim) {
            case 1:
                takvim.dersler();
                break;
            case 2:
                takvim.randevular();
                break;
            case 3:
                takvim.izinler();
                break;
            case 4:
                new MaliMenu(okul, oturum, girdi).maaslar();
                break;
            case 5:
                new KayitMenusu(okul, oturum, girdi).sifrem();
                break;
        }
        return secim;
    }

    private int calisanMenusu() {
        MaliMenu mali = new MaliMenu(okul, oturum, girdi);
        System.out.println("1 - Maaş bilgileri");
        int son = 2;
        if (oturum.rol() == Rol.KANTINCI) {
            System.out.println("2 - Kantin geliri");
            son = 3;
        }
        System.out.println(son + " - Şifremi değiştir");
        int secim = secimAl(son);
        switch (secim) {
            case 1:
                mali.maaslar();
                break;
            case 2:
                if (oturum.rol() == Rol.KANTINCI) {
                    mali.kantin();
                } else {
                    new KayitMenusu(okul, oturum, girdi).sifrem();
                }
                break;
            case 3:
                new KayitMenusu(okul, oturum, girdi).sifrem();
                break;
        }
        return secim;
    }

    // her çalışanın ortak kullandığı işlemler
    protected Kisi kisiSec(List<Kisi> kisiler) {
        for (int i = 0; i < kisiler.size(); i++) {
            Kisi kisi = kisiler.get(i);
            if (kisi instanceof Ogretmen) {
                Ogretmen hoca = (Ogretmen) kisi;
                System.out.println((i + 1) + " - " + hoca.brans() + " - " + hoca.ad() + " (" + hoca.kod() + ")");
            } else {
                System.out.println((i + 1) + " - " + kisi);
            }
        }
        int sira = girdi.sira(kisiler.size());
        return kisiler.get(sira);
    }

    protected String bagliKod() {
        if (oturum.kisi() instanceof Veli) {
            Veli veli = (Veli) oturum.kisi();
            return veli.ogrenciKodu();
        }
        return oturum.kod();
    }

    protected String ogrenciKodu() {
        if (oturum.yonetim()) {
            return kisiSec(okul.kisiler(Rol.OGRENCI)).kod();
        }
        return bagliKod();
    }

    protected String ogretmenKodu() {
        if (oturum.yonetim()) {
            return kisiSec(okul.kisiler(Rol.OGRETMEN)).kod();
        }
        return oturum.kod();
    }

    protected Vardiya vardiyaSec() {
        int secim = girdi.sayi("1 - Sabah, 2 - Öğleden sonra", 1, 2);
        if (secim == 1) {
            return Vardiya.SABAH;
        }
        return Vardiya.OGLE;
    }
}
