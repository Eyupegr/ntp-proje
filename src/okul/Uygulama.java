package okul;

import meslekler.Rektor;

import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;

public class Uygulama {
    private Girdi girdi = new Girdi();

    public void baslat() {
        System.out.println("--- OKUL YÖNETİM SİSTEMİ ---");
        System.out.println("Bir işlemden vazgeçmek için / girin.");

        // İki program aynı dosyaya aynı anda yazmasın.
        Path yol = Path.of("okul.lock");
        try (FileChannel kanal = FileChannel.open(yol, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock kilit = kanal.tryLock()) {
            if (kilit == null) {
                System.out.println("Uygulama zaten açık.");
                return;
            }
            baslangicMenusu();
        } catch (Girdi.GirisBitti hata) {
            System.out.println("Oturum kapatıldı.");
        } catch (IOException hata) {
            System.out.println("Dosya işlemi tamamlanamadı. " + hata.getMessage());
        }
    }

    private void baslangicMenusu() throws IOException {
        while (true) {
            System.out.println("\n--- OKUL SEÇİMİ ---");
            System.out.println("1 - Örnek okulla başla");
            System.out.println("2 - Boş okul oluştur");
            System.out.println("3 - Kayıtlı okulu aç");
            System.out.println("0 - Çıkış");
            try {
                int secim = girdi.sayi("Seçim", 0, 3);
                switch (secim) {
                    case 1:
                        yeniOkul(true);
                        break;
                    case 2:
                        yeniOkul(false);
                        break;
                    case 3:
                        kayitliOkul();
                        break;
                    case 0:
                        return;
                }
            } catch (OkulHatasi hata) {
                System.out.println(hata.getMessage());
            }
        }
    }

    private void yeniOkul(boolean ornek) throws IOException {
        Okul okul;
        String tur;
        Oturum ilkOturum = null;
        if (ornek) {
            tur = "ornek";
            okul = OrnekOkul.olustur();
            System.out.println("Örnek hesaplar   rektor   ntp   ogrenci   veli   kantinci");
            System.out.println("Ortak örnek şifre   " + OrnekOkul.PAROLA);
        } else {
            tur = "bos";
            System.out.println("Kurucu rektörün kullanıcı kodu rektor. En az 6 karakterli şifre seçin.");
            String ad = girdi.metin("Rektörün adı soyadı");
            String parola = girdi.sifre();
            okul = new Okul(new Rektor("rektor", ad, parola));
            ilkOturum = okul.giris("rektor", parola);
        }

        // Önceki kaydı silmeden yeni bir dosya adı bul.
        String ad = "okul.dat";
        int sira = 1;
        while (new File(ad).exists()) {
            ad = "okul-" + tur + "-" + sira + ".dat";
            sira++;
        }
        VeriDosyasi dosya = new VeriDosyasi(Path.of(ad));
        dosya.kaydet(okul);
        System.out.println("Okul kaydedildi. " + kayitBasligi(okul, ad));
        System.out.println("Sonraki açılışta 3 - Kayıtlı okulu aç seçeneğini kullanın.");
        if (ilkOturum != null) {
            System.out.println("Giriş için rektor veya " + okul.rektorAdi() + " yazabilirsiniz.");
            AnaMenu menu = new AnaMenu(okul, ilkOturum, girdi);
            menu.calistir(dosya);
        }
        girisEkrani(okul, dosya, ad);
    }

    private String kayitBasligi(Okul okul, String dosyaAdi) {
        return "Rektör " + okul.rektorAdi() + " (" + dosyaAdi + ")";
    }

    private void kayitliOkul() throws IOException {
        ArrayList<String> kayitlar = new ArrayList<>();
        if (new File("okul.dat").isFile()) {
            kayitlar.add("okul.dat");
        }
        File klasor = new File(".");
        String[] adlar = klasor.list();
        if (adlar == null) {
            throw new OkulHatasi("Klasör okunamadı.");
        }
        Arrays.sort(adlar);
        for (String ad : adlar) {
            if (ad.matches("okul-(ornek|bos)-[0-9]+[.]dat") && new File(ad).isFile()) {
                kayitlar.add(ad);
            }
        }
        if (kayitlar.isEmpty()) {
            System.out.println("Henüz kayıt yok. 1 veya 2 ile okul oluştur.");
            return;
        }
        int secim = 1;
        if (kayitlar.size() > 1) {
            for (int i = 0; i < kayitlar.size(); i++) {
                String dosyaAdi = kayitlar.get(i);
                try {
                    Okul kayit = new VeriDosyasi(Path.of(dosyaAdi)).oku();
                    System.out.println((i + 1) + " - " + kayitBasligi(kayit, dosyaAdi));
                } catch (IOException | OkulHatasi hata) {
                    System.out.println((i + 1) + " - " + dosyaAdi + " (okunamadı)");
                }
            }
            System.out.println("0 - Geri");
            secim = girdi.sayi("Kayıt", 0, kayitlar.size());
            if (secim == 0) {
                return;
            }
        }
        String ad = kayitlar.get(secim - 1);
        VeriDosyasi dosya = new VeriDosyasi(Path.of(ad));
        Okul okul;
        try {
            okul = dosya.oku();
            OrnekOkul.eskiKodlariGuncelle(okul);
        } catch (IOException hata) {
            System.out.println("Kayıt açılamadı. " + hata.getMessage());
            return;
        }
        girisEkrani(okul, dosya, ad);
    }

    private void girisEkrani(Okul okul, VeriDosyasi dosya, String ad) throws IOException {
        while (true) {
            System.out.println("\n--- OTURUM AÇ / " + kayitBasligi(okul, ad) + " ---");
            System.out.println("Kurucu rektör için rektor veya " + okul.rektorAdi() + " yazın.");
            System.out.println("0 - Okul seçimine dön");
            try {
                String kod = girdi.metin("Kullanıcı kodu veya rektörün adı soyadı");
                if (kod.equals("0")) {
                    return;
                }
                Oturum oturum = okul.giris(kod, girdi.sifre());
                AnaMenu menu = new AnaMenu(okul, oturum, girdi);
                menu.calistir(dosya);
            } catch (OkulHatasi hata) {
                System.out.println(hata.getMessage());
            }
        }
    }
}
