package okul;

import java.io.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.*;
import java.util.List;
import java.util.function.Function;

final class Girdi {
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private final BufferedReader okuyucu = new BufferedReader(System.console() == null
            ? new InputStreamReader(System.in, java.nio.charset.StandardCharsets.UTF_8) : System.console().reader());

    static String tarihYaz(LocalDate tarih) { return tarih.format(TARIH); }

    String oku(String etiket) {
        System.out.print(etiket + " > ");
        System.out.flush();
        try {
            String veri = okuyucu.readLine();
            if (veri == null) throw new GirisBitti();
            if (veri.strip().equals("/")) throw new OkulHatasi("İşlemden vazgeçildi.");
            return veri.strip();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    String metin(String etiket) { return OkulHatasi.metin(oku(etiket)); }

    String sifre() {
        if (System.console() == null) return metin("Şifre");
        char[] deger = System.console().readPassword("Şifre > ");
        if (deger == null) throw new GirisBitti();
        String parola = new String(deger).strip();
        java.util.Arrays.fill(deger, '\0');
        if (parola.equals("/")) throw new OkulHatasi("İşlemden vazgeçildi.");
        return OkulHatasi.metin(parola);
    }

    int sayi(String etiket, int alt, int ust) {
        try {
            int secim = Integer.parseInt(oku(etiket));
            if (secim >= alt && secim <= ust) return secim;
        } catch (NumberFormatException ignored) {
            // Tüm hatalı seçimler için geçerli aralığı göster.
        }
        throw new OkulHatasi(alt + " ile " + ust + " arasında tam sayı girin.");
    }

    BigDecimal para(String etiket) {
        String metin = oku(etiket + " (TL)").replace(',', '.');
        OkulHatasi.gerekli(metin.matches("[0-9]{1,12}([.][0-9]{1,2})?"), "Örnek tutar 1500,50");
        return Para.tutar(new BigDecimal(metin));
    }

    LocalDate tarih() {
        String deger = oku("Tarih (gg.aa.yyyy, bugün için Enter)");
        try {
            return deger.isEmpty() ? LocalDate.now() : LocalDate.parse(deger, TARIH);
        } catch (DateTimeParseException e) {
            throw new OkulHatasi("Geçerli bir tarih girin. Örnek 25.12.2026");
        }
    }

    YearMonth ay() {
        String deger = oku("Ay (yyyy-aa, bu ay için Enter)");
        try {
            return deger.isEmpty() ? YearMonth.now() : YearMonth.parse(deger);
        } catch (DateTimeParseException e) {
            throw new OkulHatasi("Geçerli bir ay girin. Örnek 2026-12");
        }
    }

    boolean onay(String etiket) {
        return oku(etiket + " (e/h)").equalsIgnoreCase("e");
    }

    <T> T sec(String baslik, List<T> liste, Function<T, String> yaz) {
        OkulHatasi.gerekli(!liste.isEmpty(), "Uygun kayıt bulunamadı.");
        for (int i = 0; i < liste.size(); i++) System.out.printf("  %2d  %s%n", i + 1, yaz.apply(liste.get(i)));
        return liste.get(sayi(baslik, 1, liste.size()) - 1);
    }

    static final class GirisBitti extends RuntimeException {}
}
