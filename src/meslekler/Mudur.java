package meslekler;

import okul.Calisan;
import okul.Rol;

public final class Mudur extends Calisan {
    public Mudur(String kod, String ad, String parola) {
        super(kod, ad, parola, 30000);
    }

    @Override
    public Rol rol() { return Rol.MUDUR; }
}
