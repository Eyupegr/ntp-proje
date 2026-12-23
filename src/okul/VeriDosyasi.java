package okul;

import java.io.*;
import java.nio.file.*;
import java.util.Set;

final class VeriDosyasi {
    private static final Set<String> TASINAN_MESLEKLER = Set.of(
            "Rektor", "Mudur", "MudurYardimcisi", "Ogretmen",
            "Temizlikci", "Guvenlik", "Memur", "Kantinci"
    );

    private final Path yol;

    VeriDosyasi(Path yol) { this.yol = yol.toAbsolutePath(); }

    Okul oku() throws IOException {
        try (ObjectInputStream akis = new ObjectInputStream(Files.newInputStream(yol)) {
            @Override
            protected ObjectStreamClass readClassDescriptor() throws IOException, ClassNotFoundException {
                ObjectStreamClass tanim = super.readClassDescriptor();
                String ad = tanim.getName();
                if (ad.startsWith("okul.") && TASINAN_MESLEKLER.contains(ad.substring(5))) {
                    return ObjectStreamClass.lookup(Class.forName("meslekler." + ad.substring(5)));
                }
                return tanim;
            }
        }) {
            akis.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                    "maxdepth=32;maxrefs=500000;maxarray=500000;okul.*;meslekler.*;java.base/*;!*"));
            Object kayit = akis.readObject();
            if (kayit instanceof Okul) {
                return (Okul) kayit;
            }
            throw new IOException("Geçersiz okul verisi.");
        } catch (ClassNotFoundException e) {
            throw new IOException("Kayıt sürümü uyumsuz.", e);
        }
    }

    // Tamamlanmamış bir yazma, son başarılı kaydın üzerine geçmesin.
    void kaydet(Okul okul) throws IOException {
        Path gecici = Files.createTempFile(yol.getParent(), "okul-", ".tmp");
        try {
            try (ObjectOutputStream akis = new ObjectOutputStream(Files.newOutputStream(gecici))) {
                akis.writeObject(okul);
            }
            try {
                Files.move(gecici, yol, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(gecici, yol, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(gecici);
        }
    }
}
