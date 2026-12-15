package okul;

abstract class MenuTemeli {
    protected final Okul okul;
    protected final Oturum oturum;
    protected final Girdi girdi;

    MenuTemeli(Okul okul, Oturum oturum, Girdi girdi) {
        this.okul = okul;
        this.oturum = oturum;
        this.girdi = girdi;
    }

    protected <T extends Kisi> T kisiSec(Class<T> tip) {
        return girdi.sec("Kişi numarası", okul.liste(tip), Kisi::toString);
    }

    protected String bagliKod() {
        return oturum.kisi() instanceof Veli veli ? veli.ogrenciKodu() : oturum.kod();
    }

    protected String ogrenciKodu() {
        return oturum.yonetim() ? kisiSec(Ogrenci.class).kod() : bagliKod();
    }

    protected String ogretmenKodu() {
        return oturum.yonetim() ? kisiSec(Ogretmen.class).kod() : oturum.kod();
    }

    protected Vardiya vardiyaSec() {
        return girdi.sec("Vardiya", java.util.List.of(Vardiya.values()), Vardiya::toString);
    }
}
