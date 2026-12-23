package okul;

import meslekler.Ogretmen;
import meslekler.Rektor;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.util.List;

import static java.time.DayOfWeek.MONDAY;

// Her çalıştırmada yalıtılmış örnek veriler kullanır. Gerçek okul.dat dosyasına dokunmaz.
public final class SistemTesti {
    private static int adet;
    private final Okul okul = OrnekOkul.olustur();
    private final Oturum rektor = gir("rektor");
    private final Oturum veli = gir("veli");
    private final Oturum ogrenci = gir("ogrenci");
    private final Oturum ogretmen = gir("ntp");
    private final DersPlani plan = new DersPlani(okul);

    private Oturum gir(String kod) { return okul.giris(kod, OrnekOkul.PAROLA); }

    private static void kontrol(boolean kosul, String konu) {
        if (!kosul) throw new AssertionError(konu);
        adet++;
    }

    // Hatalı işlem OkulHatasi verirse test geçer. İşlem kabul edilirse test durur.
    private void rollerVeDersler() {
        try {
            okul.giris("rektor", "yanlis");
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            veli.ogrenci("berk");
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            plan.program(ogrenci, "cem");
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            plan.program(ogretmen, "veri");
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            new KayitServisi(okul, gir("mudur")).kaydet(new Rektor("yeni", "A", "123456"));
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        kontrol(DersPlani.gerekenOgretmen(0) == 0 && DersPlani.gerekenOgretmen(30) == 6
                && DersPlani.gerekenOgretmen(31) == 12, "Şube kapasitesi");
        kontrol(okul.kisiler(Rol.OGRETMEN).size() == 6, "Altı ders için altı öğretmen");
        Ogretmen hoca = okul.ogretmen("ntp");
        kontrol(hoca.ad().equals("SUAT UĞURLU") && hoca.brans().equals("Nesne Tabanlı Programlama Temelleri"),
                "Nesne tabanlı programlama öğretmeni");
        kontrol(plan.program(ogrenci, "ogrenci").size() == 30, "Öğrenci programı");
        kontrol(plan.program(veli, "ogrenci").equals(plan.program(ogrenci, "ogrenci")), "Veli programı");
        for (Kisi kisi : okul.kisiler(Rol.OGRETMEN)) {
            Ogretmen o = (Ogretmen) kisi;
            List<Ders> dersler = plan.program(rektor, o.kod());
            boolean gunlerDogru = dersler.size() == 5;
            boolean saatlerDogru = true;
            for (int i = 0; i < dersler.size(); i++) {
                Ders ders = dersler.get(i);
                if (ders.gun().getValue() != i + 1) gunlerDogru = false;
                if (!o.vardiya().icerir(ders.saat())) saatlerDogru = false;
            }
            kontrol(gunlerDogru, "Beş ders");
            kontrol(saatlerDogru, "Vardiya sınırı");
        }
        try {
            plan.tasi(rektor, "ntp", MONDAY, 9);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            plan.tasi(ogretmen, "ntp", MONDAY, 11);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            plan.tasi(rektor, "ntp", MONDAY, 14);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            plan.vardiyaAta(rektor, "ntp", Vardiya.OGLE);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        plan.vardiyaAta(rektor, "mantik", Vardiya.SABAH);
        boolean sabah = true;
        for (Ders ders : plan.program(rektor, "mantik")) {
            if (ders.saat() >= 13) sabah = false;
        }
        kontrol(sabah, "Vardiya değişimi");
        plan.vardiyaAta(rektor, "mantik", Vardiya.OGLE);
        plan.tasi(rektor, "mantik", MONDAY, 16);
        boolean cakisma = false;
        for (Ders a : okul.dersler) {
            for (Ders b : okul.dersler) {
                if (a != b && a.sube() == b.sube() && a.ayniSaat(b)) cakisma = true;
            }
        }
        kontrol(!cakisma && okul.dersler.size() == 30, "Şube çakışması");
        kontrol(plan.program(rektor, "mantik").get(0).saat() == 16, "Ders saatini taşıma");
    }

    private void takvim() {
        TakvimServisi hoca = new TakvimServisi(okul, ogretmen);
        TakvimServisi aile = new TakvimServisi(okul, veli);
        TakvimServisi idare = new TakvimServisi(okul, rektor);
        Randevu r = okul.randevular.get(0);
        LocalDate tarih = r.tarih();
        try {
            hoca.saatAc("ntp", tarih, 8);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            hoca.saatAc("ntp", tarih, 11);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            hoca.saatAc("cebir", tarih, 12);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            hoca.izinIste("ntp", tarih.minusYears(1), "Mazeret");
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        Randevu ders = hoca.saatAc("ntp", tarih, 9);
        try {
            aile.ayir(ders, "ogrenci");
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        aile.ayir(r, "ogrenci");
        try {
            idare.ayir(r, "berk");
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            new TakvimServisi(okul, gir("cem")).iptal(r);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            plan.tasi(rektor, "veri", MONDAY, r.saat());
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        hoca.izinIste("ntp", tarih, "Sağlık randevusu");
        Izin izin = okul.izinler.get(0);
        try {
            hoca.kararVer(izin, true);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            idare.kararVer(izin, true);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        aile.iptal(r);
        idare.kararVer(izin, true);
        kontrol(plan.izinli("ntp", tarih), "İzin onayı");
        try {
            hoca.saatAc("ntp", tarih, 13);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            aile.ayir(r, "ogrenci");
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        idare.kararVer(izin, false);
        kontrol(!plan.izinli("ntp", tarih), "İzin iptali");
        hoca.saatKapat(ders);
        aile.ayir(r, "ogrenci");
    }

    private void finans() {
        MaliIsler aile = new MaliIsler(okul, veli);
        MaliIsler mali = new MaliIsler(okul, rektor);
        kontrol(okul.calisan("mudur").maas().intValue() == 30000, "Müdür maaşı");
        kontrol(okul.calisan("yardimci").maas().intValue() == 20000, "Yardımcı maaşı");
        kontrol(okul.calisan("ntp").maas().intValue() == 10000, "Öğretmen maaşı");
        try {
            aile.maasAta("memur", BigDecimal.TEN);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        mali.maasAta("memur", new BigDecimal("11200.50"));
        kontrol(okul.calisan("memur").maas().equals(new BigDecimal("11200.50")), "Maaş düzenleme");
        try {
            aile.ode("cem", BigDecimal.TEN);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            aile.ode("ogrenci", BigDecimal.ZERO);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        try {
            aile.ode("ogrenci", BigDecimal.valueOf(12001));
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        aile.ode("ogrenci", new BigDecimal("1000.25"));
        kontrol(ogrenci.ogrenci("ogrenci").borc().equals(new BigDecimal("10999.75")), "Ortak bakiye");
        try {
            aile.gelirGir("kantinci", YearMonth.now(), BigDecimal.TEN);
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        KantinGeliri g = mali.gelirGir("kantinci", YearMonth.now(), new BigDecimal("100.05"));
        kontrol(g.okulPayi().equals(new BigDecimal("30.02")) && g.kalan().equals(new BigDecimal("70.03")),
                "Kantin payı ve yuvarlama");
        new MaliIsler(okul, gir("kantinci")).gelirGir("kantinci", YearMonth.now(), BigDecimal.TEN);
        kontrol(okul.gelirler.size() == 1, "Aylık gelir düzeltmesi");
    }

    private void gorusmeSaati() {
        TakvimServisi ogretmenTakvimi = new TakvimServisi(okul, ogretmen);
        TakvimServisi ogrenciTakvimi = new TakvimServisi(okul, ogrenci);
        TakvimServisi veliTakvimi = new TakvimServisi(okul, veli);
        Ogrenci ada = okul.ogrenci("ogrenci");
        LocalDate pazartesi = okul.randevular.get(0).tarih();
        for (int gun = 0; gun < 5; gun++) {
            LocalDate tarih = pazartesi.plusDays(gun);
            boolean uygunSaatVar = false;
            for (Randevu r : okul.randevular) {
                if (r.tarih().equals(tarih) && ogrenciTakvimi.uygun(r, ada)) {
                    uygunSaatVar = true;
                    break;
                }
            }
            kontrol(uygunSaatVar, "Hafta içi randevu");
        }
        LocalDate tarih = pazartesi.plusWeeks(1);

        Randevu randevu = ogretmenTakvimi.saatAc("ntp", tarih, 11);
        kontrol(randevu.bos() && okul.randevular.contains(randevu), "Öğretmen saat açtı");
        kontrol(ogrenciTakvimi.uygun(randevu, ada), "Öğrenciye uygun görüşme saati");
        ogrenciTakvimi.ayir(randevu, ada.kod());
        kontrol(ada.kod().equals(randevu.ogrenci()), "Öğrenci randevu aldı");
        kontrol(!veliTakvimi.uygun(randevu, ada), "Dolu saat tekrar alınamaz");
        veliTakvimi.iptal(randevu);
        kontrol(randevu.bos(), "Veli randevuyu iptal etti");
        ogretmenTakvimi.saatKapat(randevu);
        kontrol(!okul.randevular.contains(randevu), "Öğretmen boş saati kapattı");
    }

    private void eskiKayit() {
        Okul eski = OrnekOkul.olustur();
        String ders = "Nesne Tabanlı Programlama Temelleri";
        eski.ogretmenKoduGuncelle("ntp", "ogretmen", ders);
        eski.randevular.get(0).ayir("ogrenci");
        Izin izin = new Izin("ogretmen", LocalDate.now(), "Mazeret");
        izin.kararVer(Izin.Durum.ONAYLANDI);
        eski.izinler.add(izin);

        OrnekOkul.eskiKodlariGuncelle(eski);
        OrnekOkul.eskiKodlariGuncelle(eski);
        Oturum hoca = eski.giris("ntp", OrnekOkul.PAROLA);
        kontrol(new DersPlani(eski).program(hoca, "ntp").size() == 5, "Yeni kodla dersler");
        kontrol(eski.randevular.get(0).ogretmen().equals("ntp")
                && eski.randevular.get(0).ogrenci().equals("ogrenci"), "Yeni kodla randevu");
        kontrol(eski.izinler.get(0).ogretmen().equals("ntp")
                && eski.izinler.get(0).durum() == Izin.Durum.ONAYLANDI, "Yeni kodla izin");
    }

    private void kayitlar() throws Exception {
        KayitServisi kayit = new KayitServisi(okul, rektor);
        for (int i = 5; i <= 31; i++) {
            kayit.ogrenciEkle("no" + i, "Öğrenci " + i, "okul01", BigDecimal.TEN);
        }
        kontrol(okul.ogrenci("no30").sube() == 1 && okul.ogrenci("no31").sube() == 2,
                "Yeni şubeye otomatik geçiş");
        kayit.kaydet(new Ogretmen("veri2", "Esra", "okul01", "Veri Yapıları ve Algoritmalar", Vardiya.SABAH));
        kontrol(plan.program(rektor, "no31").size() == 5, "İkinci şube programı");
        try {
            kayit.kaydet(new Ogretmen("veri2", "Ali", "okul01", "Veri Yapıları ve Algoritmalar", Vardiya.SABAH));
            throw new AssertionError("Geçersiz işlem kabul edildi.");
        } catch (OkulHatasi hata) {
            adet++;
        }
        kontrol(okul.dersler.size() == 35, "Hatalı kayıtta programın korunması");
        Path yol = Files.createTempFile("okul-test", ".dat");
        try {
            VeriDosyasi dosya = new VeriDosyasi(yol);
            dosya.kaydet(okul);
            Okul tekrar = dosya.oku();
            kontrol(tekrar.giris("veli", OrnekOkul.PAROLA).ogrenci("ogrenci").borc()
                    .equals(new BigDecimal("10999.75")), "Dosyadan bakiye ve hesap bilgisi");
            kontrol(tekrar.randevular.get(0).ogrenci().equals("ogrenci"), "Dosyadan randevu");
            kontrol(tekrar.dersler.size() == 35, "Dosyadan ders programı");
            kontrol(tekrar.ogretmen("istatistik").brans().equals("Olasılık ve İstatistik"), "Altıncı dersin kaydı");
        } finally {
            Files.deleteIfExists(yol);
        }
    }

    private void bosOkulGirisi() throws Exception {
        Okul yeni = new Okul(new Rektor("rektor", "Deniz Yılmaz", "okul01"));
        Path yol = Files.createTempFile("bos-okul-test", ".dat");
        try {
            VeriDosyasi dosya = new VeriDosyasi(yol);
            dosya.kaydet(yeni);
            Okul kayit = dosya.oku();
            kontrol(kayit.rektorAdi().equals("Deniz Yılmaz"), "Listede kayıtlı rektör");
            kontrol(kayit.giris("rektor", "okul01").rektor(), "Rektör koduyla giriş");
            kontrol(kayit.giris("deniz yılmaz", "okul01").rektor(), "Rektör adıyla giriş");
            try {
                kayit.giris("Deniz Yılmaz", "yanlis");
                throw new AssertionError("Yanlış şifre kabul edildi.");
            } catch (OkulHatasi hata) {
                adet++;
            }
            try {
                kayit.giris("Aylin Kaya", "okul01");
                throw new AssertionError("Başka okulun rektörü kabul edildi.");
            } catch (OkulHatasi hata) {
                adet++;
            }
        } finally {
            Files.deleteIfExists(yol);
        }
    }

    public static void main(String[] args) throws Exception {
        SistemTesti test = new SistemTesti();
        test.rollerVeDersler();
        test.takvim();
        test.finans();
        test.gorusmeSaati();
        test.eskiKayit();
        test.kayitlar();
        test.bosOkulGirisi();
        System.out.println("OK - " + adet + " test");
    }
}
