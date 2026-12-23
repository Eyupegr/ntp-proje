package meslekler;

import okul.Kisi;
import okul.Rol;

public final class Rektor extends Kisi {
    public Rektor(String kod, String ad, String parola) {
        super(kod, ad, parola);
    }

    @Override
    public Rol rol() { return Rol.REKTOR; }
}
