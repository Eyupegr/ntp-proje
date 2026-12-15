package okul;

import java.io.Serializable;
import java.time.DayOfWeek;

public record Ders(String ogretmen, int sube, DayOfWeek gun, int saat) implements Serializable {
    boolean ayniSaat(Ders diger) {
        return gun == diger.gun && saat == diger.saat;
    }
}
