package okul;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

public final class Kulup implements Serializable {
    private final String ad;
    private final List<Etkinlik> etkinlikler = new ArrayList<>();
    private final Set<String> uyeler = new LinkedHashSet<>();

    Kulup(String ad) { this.ad = OkulHatasi.metin(ad); }

    public String ad() { return ad; }
    public List<Etkinlik> etkinlikler() { return List.copyOf(etkinlikler); }
    public Set<String> uyeler() { return Set.copyOf(uyeler); }

    public BigDecimal butce(BigDecimal birim) {
        return birim.multiply(BigDecimal.valueOf(etkinlikler.size()));
    }

    void etkinlikEkle(Etkinlik etkinlik) {
        OkulHatasi.gerekli(!etkinlikler.contains(etkinlik), "Bu etkinlik zaten kayıtlı.");
        etkinlikler.add(etkinlik);
    }

    void etkinlikSil(Etkinlik etkinlik) { etkinlikler.remove(etkinlik); }

    void uyelik(String kod, boolean katil) {
        if (katil) uyeler.add(kod);
        else uyeler.remove(kod);
    }
}
