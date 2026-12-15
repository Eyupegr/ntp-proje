package okul;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;

final class Okul implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<String, Kisi> kisiler = new LinkedHashMap<>();
    final List<Ders> dersler = new ArrayList<>();
    final List<Randevu> randevular = new ArrayList<>();
    final List<Izin> izinler = new ArrayList<>();
    final List<Kulup> kulupler = new ArrayList<>();
    final Map<YearMonth, DenemeSinavi> sinavlar = new TreeMap<>();
    final List<KantinGeliri> gelirler = new ArrayList<>();
    private BigDecimal etkinlikBedeli = BigDecimal.valueOf(1000);

    Okul(Rektor rektor) { ekle(rektor); }

    void ekle(Kisi kisi) {
        OkulHatasi.gerekli(kisiler.putIfAbsent(kisi.kod(), kisi) == null, "Bu kullanıcı kodu zaten var.");
    }

    Kisi bul(String kod) {
        Kisi kisi = kisiler.get(kod);
        OkulHatasi.gerekli(kisi != null, "Kullanıcı bulunamadı.");
        return kisi;
    }

    <T extends Kisi> T bul(String kod, Class<T> tip) {
        Kisi kisi = bul(kod);
        OkulHatasi.gerekli(tip.isInstance(kisi), "Seçilen kişi bu işlem için uygun değil.");
        return tip.cast(kisi);
    }

    <T extends Kisi> List<T> liste(Class<T> tip) {
        return kisiler.values().stream().filter(tip::isInstance).map(tip::cast).toList();
    }

    Oturum giris(String kod, String parola) {
        Kisi kisi = kisiler.get(kod);
        OkulHatasi.gerekli(kisi != null && kisi.dogrula(parola), "Kullanıcı kodu veya şifre yanlış.");
        return new Oturum(this, kisi);
    }

    BigDecimal etkinlikBedeli() { return etkinlikBedeli; }
    void bedelAta(BigDecimal ucret) { etkinlikBedeli = Para.tutar(ucret); }
}
