package meslekler;

import okul.Calisan;
import okul.Rol;

import java.math.BigDecimal;

public final class Temizlikci extends Calisan {
    public Temizlikci(String kod, String ad, String parola, BigDecimal maas) {
        super(kod, ad, parola, maas);
    }

    @Override
    public Rol rol() { return Rol.TEMIZLIKCI; }
}
