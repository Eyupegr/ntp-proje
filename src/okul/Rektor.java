package okul;

public final class Rektor extends Kisi {
    public Rektor(String kod, String ad, String parola) {
        super(kod, ad, parola);
    }

    @Override
    public Rol rol() { return Rol.REKTOR; }
}
