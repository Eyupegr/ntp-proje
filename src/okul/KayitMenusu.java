package okul;

import java.util.Arrays;

final class KayitMenusu extends MenuTemeli {
    private final KayitServisi servis;

    KayitMenusu(Okul okul, Oturum oturum, Girdi girdi) {
        super(okul, oturum, girdi);
        servis = new KayitServisi(okul, oturum);
    }

    void ihtiyac() {
        int mevcut = okul.liste(Ogretmen.class).size();
        int sayi = okul.liste(Ogrenci.class).size();
        int gereken = DersPlani.gerekenOgretmen(sayi);
        System.out.printf("  Öğrenci %d   /   Öğretmen %d   /   Gereken %d   /   Açık %d%n",
                sayi, mevcut, gereken, Math.max(0, gereken - mevcut));
    }

    void menu() {
        System.out.println("  1  Kayıt sorgula    2  Tüm kişiler    3  Öğretmen ihtiyacı");
        if (oturum.mali()) System.out.println("  4  Yeni kişi kaydet");
        if (oturum.rektor()) System.out.println("  5  Bilgileri düzenle veya şifre sıfırla");
        switch (girdi.sayi("Seçim", 1, oturum.rektor() ? 5 : oturum.mali() ? 4 : 3)) {
            case 1 -> yaz(okul.bul(girdi.metin("Kullanıcı kodu")));
            case 2 -> okul.liste(Kisi.class).forEach(this::yaz);
            case 3 -> {
                ihtiyac();
                int sayi = girdi.sayi("Planlanan toplam öğrenci sayısı", 0, 1000000);
                System.out.println("  Gereken öğretmen sayısı  " + DersPlani.gerekenOgretmen(sayi));
            }
            case 4 -> yeni();
            case 5 -> duzenle();
        }
    }

    private void yaz(Kisi kisi) {
        String detay = "";
        if (kisi instanceof Ogretmen o) detay = o.brans() + ", " + o.vardiya();
        if (kisi instanceof Ogrenci o) detay = "Şube " + o.sube();
        if (kisi instanceof Veli v) detay = "Öğrenci " + okul.bul(v.ogrenciKodu()).ad();
        System.out.printf("  %-15s %-22s %-19s %s%n", kisi.kod(), kisi.ad(), kisi.rol(), detay);
    }

    private void yeni() {
        var roller = Arrays.stream(Rol.values())
                .filter(r -> oturum.rektor() || (r != Rol.REKTOR && r != Rol.MUDUR)).toList();
        Rol rol = girdi.sec("Rol", roller, Rol::toString);
        String kod = girdi.metin("Kullanıcı kodu");
        String ad = girdi.metin("Ad soyad");
        String parola = girdi.sifre();
        if (rol == Rol.OGRENCI) {
            servis.ogrenciEkle(kod, ad, parola, girdi.para("Okul ücreti"));
        } else {
            Kisi kisi = switch (rol) {
                case REKTOR -> new Rektor(kod, ad, parola);
                case MUDUR -> new Mudur(kod, ad, parola);
                case YARDIMCI -> new MudurYardimcisi(kod, ad, parola);
                case OGRETMEN -> new Ogretmen(kod, ad, parola, girdi.metin("Branş"), vardiyaSec());
                case VELI -> new Veli(kod, ad, parola, kisiSec(Ogrenci.class));
                case TEMIZLIKCI -> new Temizlikci(kod, ad, parola, girdi.para("Maaş"));
                case GUVENLIK -> new Guvenlik(kod, ad, parola, girdi.para("Maaş"));
                case MEMUR -> new Memur(kod, ad, parola, girdi.para("Maaş"));
                case KANTINCI -> new Kantinci(kod, ad, parola, girdi.para("Maaş"));
                default -> throw new OkulHatasi("Geçersiz rol.");
            };
            servis.kaydet(kisi);
        }
        System.out.println("  Kayıt oluşturuldu.");
        yaz(okul.bul(kod));
        ihtiyac();
    }

    private void duzenle() {
        Kisi kisi = kisiSec(Kisi.class);
        System.out.println("  1  Ad soyad    2  Şifre");
        if (kisi instanceof Veli) System.out.println("  3  Bağlı öğrenci");
        if (kisi instanceof Ogretmen) System.out.println("  3  Branş");
        switch (girdi.sayi("Alan", 1, kisi instanceof Veli || kisi instanceof Ogretmen ? 3 : 2)) {
            case 1 -> servis.adDegistir(kisi.kod(), girdi.metin("Yeni ad soyad"));
            case 2 -> servis.sifreDegistir(kisi.kod(), girdi.sifre());
            case 3 -> {
                if (kisi instanceof Veli) servis.veliBagla(kisi.kod(), ogrenciKodu());
                else servis.bransDegistir(kisi.kod(), girdi.metin("Yeni branş"));
            }
        }
        System.out.println("  Bilgiler güncellendi.");
    }

    void sifrem() {
        System.out.println("  Yeni şifrenizi girin. En az 6 karakter kullanın.");
        servis.sifreDegistir(oturum.kod(), girdi.sifre());
        System.out.println("  Şifre değiştirildi.");
    }
}
