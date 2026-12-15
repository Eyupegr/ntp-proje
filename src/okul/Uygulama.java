package okul;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class Uygulama {
    private final Girdi girdi = new Girdi();
    private final VeriDosyasi dosya = new VeriDosyasi(Path.of("okul.dat"));

    public void baslat() {
        System.out.println("""
                ==============================================================
                   OKUL YÖNETİM SİSTEMİ                          NTP  /  2026
                ==============================================================
                   Bir işlemden vazgeçmek için / girin.
                """);
        try (var kanal = FileChannel.open(Path.of("okul.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var kilit = kanal.tryLock()) {
            if (kilit == null) {
                System.out.println("Uygulama zaten açık. Önce diğer oturumu kapatın.");
                return;
            }
            Okul okul = dosya.varMi() ? dosya.oku() : kurulum();
            while (true) {
                try {
                    System.out.println("\n  OTURUM AÇ                                      0  Çıkış");
                    String kod = girdi.metin("Kullanıcı kodu");
                    if (kod.equals("0")) return;
                    Oturum oturum = okul.giris(kod, girdi.sifre());
                    new AnaMenu(okul, oturum, girdi, dosya).calistir();
                } catch (OkulHatasi e) {
                    System.out.println("  ! " + e.getMessage());
                }
            }
        } catch (Girdi.GirisBitti e) {
            System.out.println("Oturum kapatıldı.");
        } catch (IOException | UncheckedIOException e) {
            System.err.println("Dosya işlemi tamamlanamadı. Son değişiklik kaydedilmemiş olabilir. " + e.getMessage());
        }
    }

    private Okul kurulum() throws IOException {
        while (true) {
            try {
                System.out.println("""
                          İLK KURULUM
                          1  Örnek okulla başla     17 hesap, dersler, kulüpler ve deneme
                          2  Boş okul oluştur       Kendi rektör şifreni belirle
                          0  Çıkış
                        """);
                int secim = girdi.sayi("Seçim", 0, 2);
                if (secim == 0) throw new Girdi.GirisBitti();
                Okul okul;
                if (secim == 1) {
                    okul = OrnekOkul.olustur();
                    System.out.println("  Örnek hesaplar;   rektor   ogretmen   ogrenci   veli   kantinci");
                    System.out.println("  Ortak örnek şifre   " + OrnekOkul.PAROLA);
                } else {
                    System.out.println("  Kullanıcı kodunuz rektor. En az 6 karakterli bir şifre seçin.");
                    okul = new Okul(new Rektor("rektor", girdi.metin("Ad soyad"), girdi.sifre()));
                }
                dosya.kaydet(okul);
                return okul;
            } catch (OkulHatasi e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }
}
