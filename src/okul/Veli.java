package okul;

public final class Veli extends Kisi {
    private String ogrenciKodu;

    public Veli(String kod, String ad, String parola, Ogrenci ogrenci) {
        super(kod, ad, parola);
        bagla(ogrenci);
    }

    @Override
    public Rol rol() { return Rol.VELI; }

    public String ogrenciKodu() { return ogrenciKodu; }

    void bagla(Ogrenci ogrenci) { ogrenciKodu = ogrenci.kod(); }
}
