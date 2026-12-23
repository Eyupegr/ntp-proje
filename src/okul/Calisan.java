package okul;

import java.math.BigDecimal;

public abstract class Calisan extends Kisi implements Maasli {
    private BigDecimal maas;


    protected Calisan(String kod, String ad, String parola, BigDecimal maas) {
        super(kod, ad, parola);
        maasAta(maas);
    }

    // maaşları tam sayı yaz emo!!!!!!
    protected Calisan(String kod, String ad, String parola, int lira) {
        this(kod, ad, parola, BigDecimal.valueOf(lira));
    }

    @Override
    public final BigDecimal maas() { return maas; }

    final void maasAta(BigDecimal tutar) {
        maas = Para.tutar(tutar);
    }
}
