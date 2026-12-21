package okul;

import java.io.Serializable;
import java.time.DayOfWeek;

public class Ders implements Serializable {
    private static final long serialVersionUID = 0L;
    private final String ogretmen;
    private final int sube;
    private final DayOfWeek gun;
    private final int saat;

    public Ders(String ogretmen, int sube, DayOfWeek gun, int saat) {
        this.ogretmen = ogretmen;
        this.sube = sube;
        this.gun = gun;
        this.saat = saat;
    }

    public String ogretmen() { return ogretmen; }
    public int sube() { return sube; }
    public DayOfWeek gun() { return gun; }
    public int saat() { return saat; }

    boolean ayniSaat(Ders diger) {
        return gun == diger.gun && saat == diger.saat;
    }
}
