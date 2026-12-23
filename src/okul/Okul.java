package okul;

import meslekler.Ogretmen;
import meslekler.Rektor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class Okul implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<String, Kisi> kisiler = new LinkedHashMap<>();

    final List<Ders> dersler = new ArrayList<>();
    final List<Randevu> randevular = new ArrayList<>();
    final List<Izin> izinler = new ArrayList<>();
    final List<KantinGeliri> gelirler = new ArrayList<>();

    Okul(Rektor rektor) {
        ekle(rektor);
    }

    void ekle(Kisi kisi) {
        if (kisiler.containsKey(kisi.kod())) {
            throw new OkulHatasi("Bu kullanıcı kodu zaten var.");
        }
        kisiler.put(kisi.kod(), kisi);
    }

    // Kod değişince aynı öğretmenin ders, izin ve randevu kayıtlarını da güncelle.
    void ogretmenKoduGuncelle(String eski, String yeni, String brans) {
        Kisi kisi = kisiler.get(eski);
        if (!(kisi instanceof Ogretmen) || kisiler.containsKey(yeni)) {
            return;
        }
        Ogretmen hoca = (Ogretmen) kisi;
        if (!hoca.brans().equals(brans)) {
            return;
        }

        // Listedeki öğretmen sırası aynı kalsın.
        List<Kisi> liste = kisiler();
        ((Kisi) hoca).kodDegistir(yeni);
        kisiler.clear();
        for (Kisi kayit : liste) {
            ekle(kayit);
        }
        for (int i = 0; i < dersler.size(); i++) {
            Ders ders = dersler.get(i);
            if (ders.ogretmen().equals(eski)) {
                dersler.set(i, new Ders(yeni, ders.sube(), ders.gun(), ders.saat()));
            }
        }
        for (int i = 0; i < izinler.size(); i++) {
            Izin izin = izinler.get(i);
            if (izin.ogretmen().equals(eski)) {
                Izin yeniIzin = new Izin(yeni, izin.tarih(), izin.mazeret());
                yeniIzin.kararVer(izin.durum());
                izinler.set(i, yeniIzin);
            }
        }
        for (int i = 0; i < randevular.size(); i++) {
            Randevu r = randevular.get(i);
            if (r.ogretmen().equals(eski)) {
                Randevu yeniRandevu = new Randevu(yeni, r.tarih(), r.saat());
                if (!r.bos()) {
                    yeniRandevu.ayir(r.ogrenci());
                }
                randevular.set(i, yeniRandevu);
            }
        }
    }

    Kisi bul(String kod) {
        Kisi kisi = kisiler.get(kod);
        if (kisi == null) {
            throw new OkulHatasi("Kullanıcı bulunamadı.");
        }
        return kisi;
    }

    // İkinci bul metodu kişinin rolünü de kontrol eder.
    Kisi bul(String kod, Rol rol) {
        Kisi kisi = bul(kod);
        if (kisi.rol() != rol) {
            throw new OkulHatasi("Kullanıcının rolü uygun değil.");
        }
        return kisi;
    }

    Ogrenci ogrenci(String kod) {
        return (Ogrenci) bul(kod, Rol.OGRENCI);
    }

    Ogretmen ogretmen(String kod) {
        return (Ogretmen) bul(kod, Rol.OGRETMEN);
    }

    Calisan calisan(String kod) {
        Kisi kisi = bul(kod);
        if (!(kisi instanceof Calisan)) {
            throw new OkulHatasi("Bu kişi çalışan değil.");
        }
        return (Calisan) kisi;
    }

    ArrayList<Kisi> kisiler() {
        return new ArrayList<>(kisiler.values());
    }

    ArrayList<Kisi> kisiler(Rol rol) {
        ArrayList<Kisi> sonuc = new ArrayList<>();
        for (Kisi kisi : kisiler.values()) {
            if (kisi.rol() == rol) {
                sonuc.add(kisi);
            }
        }
        return sonuc;
    }

    ArrayList<Calisan> calisanlar() {
        ArrayList<Calisan> sonuc = new ArrayList<>();
        for (Kisi kisi : kisiler.values()) {
            if (kisi instanceof Calisan) {
                sonuc.add((Calisan) kisi);
            }
        }
        return sonuc;
    }

    String rektorAdi() {
        return bul("rektor", Rol.REKTOR).ad();
    }

    Oturum giris(String kod, String parola) {
        Kisi kisi = kisiler.get(kod);
        // Gerçek kullanıcı kodu varsa öncelik o hesaptadır.
        if (kisi == null && rektorAdi().equalsIgnoreCase(kod)) {
            kisi = kisiler.get("rektor");
        }
        if (kisi == null || !kisi.dogrula(parola)) {
            throw new OkulHatasi("Kullanıcı kodu veya şifre yanlış.");
        }
        return new Oturum(this, kisi);
    }
}
