package okul;

import meslekler.*;

import java.util.ArrayList;

class KayitMenusu extends AnaMenu {
    private KayitServisi servis;

    KayitMenusu(Okul okul, Oturum oturum, Girdi girdi) {
        super(okul, oturum, girdi);
        servis = new KayitServisi(okul, oturum);
    }

    void ihtiyac() {
        int mevcut = okul.kisiler(Rol.OGRETMEN).size();
        int sayi = okul.kisiler(Rol.OGRENCI).size();
        int gereken = DersPlani.gerekenOgretmen(sayi);
        int eksik = Math.max(0, gereken - mevcut);
        System.out.println("Öğrenci " + sayi + " - Öğretmen " + mevcut);
        System.out.println("Gereken öğretmen " + gereken + " - Eksik " + eksik);
    }

    void menu() {
        System.out.println("1 - Kayıt sorgula");
        System.out.println("2 - Tüm kişiler");
        System.out.println("3 - Öğretmen ihtiyacı");
        int son = 3;
        if (oturum.mali()) {
            System.out.println("4 - Yeni kişi kaydet");
            son = 4;
        }
        if (oturum.rektor()) {
            System.out.println("5 - Bilgileri düzenle veya şifre sıfırla");
            son = 5;
        }
        int secim = girdi.sayi("Seçim", 1, son);
        switch (secim) {
            case 1:
                String kod = girdi.metin("Kullanıcı kodu");
                yaz(okul.bul(kod));
                break;
            case 2:
                for (Kisi kisi : okul.kisiler()) {
                    yaz(kisi);
                }
                break;
            case 3:
                ihtiyac();
                int sayi = girdi.sayi("Planlanan öğrenci sayısı", 0, 1000000);
                System.out.println("Gereken öğretmen sayısı " + DersPlani.gerekenOgretmen(sayi));
                break;
            case 4:
                yeni();
                break;
            case 5:
                duzenle();
                break;
        }
    }

    private void yaz(Kisi kisi) {
        String detay = "";
        if (kisi instanceof Ogretmen) {
            Ogretmen ogretmen = (Ogretmen) kisi;
            detay = ogretmen.brans() + ", " + ogretmen.vardiya();
        } else if (kisi instanceof Ogrenci) {
            Ogrenci ogrenci = (Ogrenci) kisi;
            detay = "Şube " + ogrenci.sube();
        } else if (kisi instanceof Veli) {
            Veli veli = (Veli) kisi;
            detay = "Öğrenci " + okul.bul(veli.ogrenciKodu()).ad();
        }
        System.out.println(kisi + "  " + detay);
    }

    private Rol rolSec() {
        ArrayList<Rol> roller = new ArrayList<>();
        for (Rol rol : Rol.values()) {
            if (!oturum.rektor() && (rol == Rol.REKTOR || rol == Rol.MUDUR)) {
                continue;
            }
            roller.add(rol);
            System.out.println(roller.size() + " - " + rol);
        }
        return roller.get(girdi.sira(roller.size()));
    }

    private void yeni() {
        Rol rol = rolSec();
        String kod = girdi.metin("Kullanıcı kodu");
        String ad = girdi.metin("Ad soyad");
        String parola = girdi.sifre();

        switch (rol) {
            case OGRENCI:
                servis.ogrenciEkle(kod, ad, parola, girdi.para("Okul ücreti"));
                break;
            case OGRETMEN:
                String brans = girdi.metin("Branş");
                servis.kaydet(new Ogretmen(kod, ad, parola, brans, vardiyaSec()));
                break;
            case VELI:
                Ogrenci ogrenci = okul.ogrenci(ogrenciKodu());
                servis.kaydet(new Veli(kod, ad, parola, ogrenci));
                break;
            case REKTOR:
                servis.kaydet(new Rektor(kod, ad, parola));
                break;
            case MUDUR:
                servis.kaydet(new Mudur(kod, ad, parola));
                break;
            case YARDIMCI:
                servis.kaydet(new MudurYardimcisi(kod, ad, parola));
                break;
            case TEMIZLIKCI:
                servis.kaydet(new Temizlikci(kod, ad, parola, girdi.para("Maaş")));
                break;
            case GUVENLIK:
                servis.kaydet(new Guvenlik(kod, ad, parola, girdi.para("Maaş")));
                break;
            case MEMUR:
                servis.kaydet(new Memur(kod, ad, parola, girdi.para("Maaş")));
                break;
            case KANTINCI:
                servis.kaydet(new Kantinci(kod, ad, parola, girdi.para("Maaş")));
                break;
        }
        System.out.println("Kayıt oluşturuldu.");
        yaz(okul.bul(kod));
        ihtiyac();
    }

    private void duzenle() {
        Kisi kisi = kisiSec(okul.kisiler());
        System.out.println("1 - Ad soyad");
        System.out.println("2 - Şifre");
        int son = 2;
        if (kisi instanceof Veli) {
            System.out.println("3 - Bağlı öğrenci");
            son = 3;
        } else if (kisi instanceof Ogretmen) {
            System.out.println("3 - Branş");
            son = 3;
        }
        int secim = girdi.sayi("Alan", 1, son);
        switch (secim) {
            case 1:
                servis.adDegistir(kisi.kod(), girdi.metin("Yeni ad soyad"));
                break;
            case 2:
                servis.sifreDegistir(kisi.kod(), girdi.sifre());
                break;
            case 3:
                if (kisi instanceof Veli) {
                    servis.veliBagla(kisi.kod(), ogrenciKodu());
                } else {
                    servis.bransDegistir(kisi.kod(), girdi.metin("Yeni branş"));
                }
                break;
        }
        System.out.println("Bilgiler güncellendi.");
    }

    void sifrem() {
        System.out.println("En az 6 karakterli yeni bir şifre girin.");
        servis.sifreDegistir(oturum.kod(), girdi.sifre());
        System.out.println("Şifre değiştirildi.");
    }
}
