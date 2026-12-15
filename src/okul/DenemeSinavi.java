package okul;

import java.io.Serializable;
import java.time.YearMonth;
import java.util.*;

public final class DenemeSinavi implements Serializable {
    private final YearMonth ay;
    private final Map<String, Integer> puanlar = new HashMap<>();

    DenemeSinavi(YearMonth ay) { this.ay = ay; }

    public YearMonth ay() { return ay; }

    void puanGir(String kod, int puan) {
        OkulHatasi.gerekli(puan >= 0 && puan <= 100, "Puan 0–100 arasında olmalı.");
        puanlar.put(kod, puan);
    }

    void puanSil(String kod) { puanlar.remove(kod); }

    public List<String> siralama() {
        return puanlar.keySet().stream()
                .sorted(Comparator.<String>comparingInt(puanlar::get).reversed().thenComparing(k -> k))
                .toList();
    }

    public List<String> ayinOgrencileri() { return siralama().stream().limit(3).toList(); }
    public Integer puan(String kod) { return puanlar.get(kod); }
}
