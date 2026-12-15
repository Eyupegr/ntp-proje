package okul;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

public final class KantinGeliri implements Serializable {
    private static final BigDecimal ORAN = new BigDecimal("0.30");
    private final String kantinci;
    private final YearMonth ay;
    private final BigDecimal gelir;

    KantinGeliri(String kantinci, YearMonth ay, BigDecimal gelir) {
        this.kantinci = kantinci;
        this.ay = ay;
        this.gelir = Para.tutar(gelir);
    }

    public String kantinci() { return kantinci; }
    public YearMonth ay() { return ay; }
    public BigDecimal gelir() { return gelir; }
    public BigDecimal okulPayi() { return gelir.multiply(ORAN).setScale(2, RoundingMode.HALF_UP); }
    public BigDecimal kalan() { return gelir.subtract(okulPayi()); }
}
