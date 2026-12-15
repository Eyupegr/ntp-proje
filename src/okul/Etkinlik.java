package okul;

import java.io.Serializable;
import java.time.LocalDate;

public record Etkinlik(String ad, LocalDate tarih) implements Serializable {
    public Etkinlik {
        ad = OkulHatasi.metin(ad);
    }
}
