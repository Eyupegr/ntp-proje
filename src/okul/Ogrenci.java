package okul;

import java.math.BigDecimal;

public final class Ogrenci extends Kisi {
    private final int sube;
    private BigDecimal ucret;
    private BigDecimal odenen = BigDecimal.ZERO;

    public Ogrenci(String kod, String ad, String parola, int sube, BigDecimal ucret) {
        super(kod, ad, parola);
        this.sube = sube;
        hesapDuzenle(ucret, BigDecimal.ZERO);
    }

    @Override
    public Rol rol() { return Rol.OGRENCI; }

    public int sube() { return sube; }
    public BigDecimal ucret() { return ucret; }
    public BigDecimal odenen() { return odenen; }
    public BigDecimal borc() { return ucret.subtract(odenen); }

    void hesapDuzenle(BigDecimal ucret, BigDecimal odenen) {
        BigDecimal toplam = Para.tutar(ucret);
        BigDecimal tahsilat = Para.tutar(odenen);
        OkulHatasi.gerekli(tahsilat.compareTo(toplam) <= 0, "Ödeme okul ücretini aşamaz.");
        this.ucret = toplam;
        this.odenen = tahsilat;
    }
}
