package meslekler;

import okul.Calisan;
import okul.Rol;

public final class MudurYardimcisi extends Calisan {
    public MudurYardimcisi(String kod, String ad, String parola) {
        super(kod, ad, parola, 20000);
    }

    @Override
    public Rol rol() { return Rol.YARDIMCI; }
}
