package okul;

public enum Vardiya {
    SABAH(8, "Sabah"), OGLE(13, "Öğleden sonra");

    private final int baslangic;
    private final String ad;

    Vardiya(int baslangic, String ad) {
        this.baslangic = baslangic;
        this.ad = ad;
    }

    public int baslangic() { return baslangic; }

    public boolean icerir(int saat) {
        return saat >= baslangic && saat < baslangic + 5;
    }

    // Beş ders saati doluysa vardiya bitiminde de bir görüşme yapılabilir.
    public boolean gorusmeyeUygun(int saat) {
        return icerir(saat) || saat == baslangic + 5;
    }

    @Override
    public String toString() {
        return String.format("%s %02d.00-%02d.00", ad, baslangic, baslangic + 5);
    }
}
