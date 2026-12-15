package okul;

public enum Rol {
    REKTOR("Rektör"), MUDUR("Müdür"), YARDIMCI("Müdür yardımcısı"),
    OGRETMEN("Öğretmen"), OGRENCI("Öğrenci"), VELI("Veli"),
    TEMIZLIKCI("Temizlikçi"), GUVENLIK("Güvenlik"), MEMUR("Memur"), KANTINCI("Kantinci");

    private final String ad;

    Rol(String ad) {
        this.ad = ad;
    }

    @Override
    public String toString() {
        return ad;
    }
}
