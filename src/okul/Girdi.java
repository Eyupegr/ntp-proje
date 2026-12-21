package okul;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

class Girdi {
    private Scanner klavye;

    Girdi() {
        if (System.console() == null) {
            klavye = new Scanner(System.in, "UTF-8");
        } else {
            klavye = new Scanner(System.console().reader());
        }
    }

    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    static String tarihYaz(LocalDate tarih) {
        return tarih.format(TARIH);
    }

    String oku(String mesaj) {
        return satirOku(mesaj + " > ");
    }

    private String satirOku(String mesaj) {
        System.out.print(mesaj);
        if (!klavye.hasNextLine()) {
            throw new GirisBitti();
        }
        String cevap = klavye.nextLine().trim();
        if (cevap.equals("/")) {
            throw new OkulHatasi("İşlemden vazgeçildi.");
        }
        return cevap;
    }

    String metin(String mesaj) {
        return OkulHatasi.metin(oku(mesaj));
    }

    String sifre() {
        if (System.console() == null) {
            return metin("Şifre");
        }
        char[] parola = System.console().readPassword("Şifre > ");
        if (parola == null) {
            throw new GirisBitti();
        }
        String sonuc = new String(parola).trim();
        java.util.Arrays.fill(parola, '\0');
        if (sonuc.equals("/")) {
            throw new OkulHatasi("İşlemden vazgeçildi.");
        }
        return OkulHatasi.metin(sonuc);
    }

    int sayi(String mesaj, int alt, int ust) {
        int deger;
        try {
            deger = Integer.parseInt(oku(mesaj));
        } catch (NumberFormatException hata) {
            throw new OkulHatasi("Tam sayı girin.");
        }
        if (deger < alt || deger > ust) {
            throw new OkulHatasi(alt + " ile " + ust + " arasında bir sayı girin.");
        }
        return deger;
    }

    // Ekranda 1 ile başlayan sıra, listede 0 ile başlar.
    int sira(int adet) {
        if (adet == 0) {
            throw new OkulHatasi("Uygun kayıt bulunamadı.");
        }
        return sayi("Seçim", 1, adet) - 1;
    }

    BigDecimal para(String mesaj) {
        return tutarOku(mesaj + " (TL) > ");
    }

    BigDecimal tutarOku(String mesaj) {
        String giris = satirOku(mesaj).replace(',', '.');
        if (giris.startsWith("-") || giris.startsWith("−")) {
            throw new OkulHatasi("Geçerli bir sayı giriniz\nÖrnek tutar 1500,50");
        }
        if (!giris.matches("[0-9]{1,12}([.][0-9]{1,2})?")) {
            throw new OkulHatasi("Örnek tutar 1500,50");
        }
        return Para.tutar(new BigDecimal(giris));
    }

    LocalDate tarih() {
        String giris = oku("Tarih (gg.aa.yyyy, bugün için Enter)");
        if (giris.isEmpty()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(giris, TARIH);
        } catch (DateTimeParseException hata) {
            throw new OkulHatasi("Geçerli bir tarih girin. Örnek 25.12.2026");
        }
    }

    YearMonth ay() {
        String giris = oku("Ay (yyyy-aa, bu ay için Enter)");
        if (giris.isEmpty()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(giris);
        } catch (DateTimeParseException hata) {
            throw new OkulHatasi("Geçerli bir ay girin. Örnek 2026-12");
        }
    }

    boolean onay(String mesaj) {
        String cevap = oku(mesaj + " (e/h)");
        return cevap.equalsIgnoreCase("e");
    }

    static class GirisBitti extends RuntimeException {
    }
}
