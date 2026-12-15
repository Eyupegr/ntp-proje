package okul;

import java.math.BigDecimal;
import java.nio.file.Files;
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
    private final Oturum ogretmen = gir("ogretmen");
    private final DersPlani plan = new DersPlani(okul);

    private Oturum gir(String kod) { return okul.giris(kod, OrnekOkul.PAROLA); }

    private static void kontrol(boolean kosul, String konu) {
        if (!kosul) throw new AssertionError(konu);
        adet++;
    }

    private static void reddedilmeli(Runnable islem) {
        try {
            islem.run();
        } catch (OkulHatasi beklenen) {
            adet++;
            return;
        }
        throw new AssertionError("Geçersiz işlem kabul edildi.");
    }

    private void rollerVeDersler() {
        reddedilmeli(() -> okul.giris("rektor", "yanlis"));
        reddedilmeli(() -> veli.ogrenci("berk"));
        reddedilmeli(() -> plan.program(ogrenci, "cem"));
        reddedilmeli(() -> plan.program(ogretmen, "turkce"));
        reddedilmeli(() -> new KayitServisi(okul, gir("mudur")).kaydet(new Rektor("yeni", "A", "123456")));
        kontrol(DersPlani.gerekenOgretmen(0) == 0 && DersPlani.gerekenOgretmen(30) == 5
                && DersPlani.gerekenOgretmen(31) == 10, "Şube kapasitesi");
        kontrol(plan.program(ogrenci, "ogrenci").size() == 25, "Öğrenci programı");
        kontrol(plan.program(veli, "ogrenci").equals(plan.program(ogrenci, "ogrenci")), "Veli programı");
        for (Ogretmen o : okul.liste(Ogretmen.class)) {
            List<Ders> dersler = plan.program(rektor, o.kod());
            kontrol(dersler.size() == 5 && dersler.stream().map(Ders::gun).distinct().count() == 5, "Beş ders");
            kontrol(dersler.stream().allMatch(d -> o.vardiya().icerir(d.saat())), "Vardiya sınırı");
        }
        reddedilmeli(() -> plan.tasi(rektor, "ogretmen", MONDAY, 9));
        reddedilmeli(() -> plan.tasi(ogretmen, "ogretmen", MONDAY, 11));
        reddedilmeli(() -> plan.tasi(rektor, "ogretmen", MONDAY, 14));
        reddedilmeli(() -> plan.vardiyaAta(rektor, "ogretmen", Vardiya.OGLE));
        plan.vardiyaAta(rektor, "spor", Vardiya.SABAH);
        kontrol(plan.program(rektor, "spor").stream().allMatch(d -> d.saat() < 13), "Vardiya değişimi");
        plan.vardiyaAta(rektor, "spor", Vardiya.OGLE);
        plan.tasi(rektor, "spor", MONDAY, 16);
        kontrol(okul.dersler.stream().map(d -> d.sube() + "-" + d.gun() + "-" + d.saat())
                .distinct().count() == 25, "Şube çakışması");
        kontrol(plan.program(rektor, "spor").getFirst().saat() == 16, "Ders saatini taşıma");
    }

    private void takvim() {
        TakvimServisi hoca = new TakvimServisi(okul, ogretmen);
        TakvimServisi aile = new TakvimServisi(okul, veli);
        TakvimServisi idare = new TakvimServisi(okul, rektor);
        Randevu r = okul.randevular.getFirst();
        LocalDate tarih = r.tarih();
        reddedilmeli(() -> hoca.saatAc("ogretmen", tarih, 8));
        reddedilmeli(() -> hoca.saatAc("ogretmen", tarih, 11));
        reddedilmeli(() -> hoca.saatAc("fen", tarih, 12));
        reddedilmeli(() -> hoca.izinIste("ogretmen", tarih.minusYears(1), "Mazeret"));
        Randevu ders = hoca.saatAc("ogretmen", tarih, 9);
        reddedilmeli(() -> aile.ayir(ders, "ogrenci"));
        aile.ayir(r, "ogrenci");
        reddedilmeli(() -> idare.ayir(r, "berk"));
        reddedilmeli(() -> new TakvimServisi(okul, gir("cem")).iptal(r));
        reddedilmeli(() -> plan.tasi(rektor, "turkce", MONDAY, r.saat()));
        hoca.izinIste("ogretmen", tarih, "Sağlık randevusu");
        Izin izin = okul.izinler.getFirst();
        reddedilmeli(() -> hoca.kararVer(izin, true));
        reddedilmeli(() -> idare.kararVer(izin, true));
        aile.iptal(r);
        idare.kararVer(izin, true);
        kontrol(plan.izinli("ogretmen", tarih), "İzin onayı");
        reddedilmeli(() -> hoca.saatAc("ogretmen", tarih, 13));
        reddedilmeli(() -> aile.ayir(r, "ogrenci"));
        idare.kararVer(izin, false);
        kontrol(!plan.izinli("ogretmen", tarih), "İzin iptali");
        hoca.saatKapat(ders);
        aile.ayir(r, "ogrenci");
    }

    private void finans() {
        MaliIsler aile = new MaliIsler(okul, veli);
        MaliIsler mali = new MaliIsler(okul, rektor);
        kontrol(okul.bul("mudur", Calisan.class).maas().intValue() == 30000, "Müdür maaşı");
        kontrol(okul.bul("yardimci", Calisan.class).maas().intValue() == 20000, "Yardımcı maaşı");
        kontrol(okul.bul("ogretmen", Calisan.class).maas().intValue() == 10000, "Öğretmen maaşı");
        reddedilmeli(() -> aile.maasAta("memur", BigDecimal.TEN));
        mali.maasAta("memur", new BigDecimal("11200.50"));
        kontrol(okul.bul("memur", Calisan.class).maas().equals(new BigDecimal("11200.50")), "Maaş düzenleme");
        reddedilmeli(() -> aile.ode("cem", BigDecimal.TEN));
        reddedilmeli(() -> aile.ode("ogrenci", BigDecimal.ZERO));
        reddedilmeli(() -> aile.ode("ogrenci", BigDecimal.valueOf(12001)));
        aile.ode("ogrenci", new BigDecimal("1000.25"));
        kontrol(ogrenci.ogrenci("ogrenci").borc().equals(new BigDecimal("10999.75")), "Ortak bakiye");
        reddedilmeli(() -> aile.gelirGir("kantinci", YearMonth.now(), BigDecimal.TEN));
        var g = mali.gelirGir("kantinci", YearMonth.now(), new BigDecimal("100.05"));
        kontrol(g.okulPayi().equals(new BigDecimal("30.02")) && g.kalan().equals(new BigDecimal("70.03")),
                "Kantin payı ve yuvarlama");
        new MaliIsler(okul, gir("kantinci")).gelirGir("kantinci", YearMonth.now(), BigDecimal.TEN);
        kontrol(okul.gelirler.size() == 1, "Aylık gelir düzeltmesi");
    }

    private void sosyal() {
        OgrenciIsleri isler = new OgrenciIsleri(okul, rektor);
        Kulup k = okul.kulupler.getFirst();
        isler.butceAyarla(BigDecimal.valueOf(750));
        kontrol(k.butce(okul.etkinlikBedeli()).intValue() == 1500, "Etkinlik bütçesi");
        isler.etkinlikSil(k, k.etkinlikler().getFirst());
        kontrol(k.butce(okul.etkinlikBedeli()).intValue() == 750, "Güncel bütçe");
        YearMonth ay = YearMonth.now();
        var sinav = okul.sinavlar.get(ay);
        kontrol(sinav.ayinOgrencileri().equals(List.of("ogrenci", "cem", "duru")), "İlk üç");
        isler.puanGir(ay, "berk", 96);
        kontrol(sinav.ayinOgrencileri().equals(List.of("berk", "ogrenci", "cem")), "Eşit puan");
        reddedilmeli(() -> isler.puanGir(ay, "berk", 101));
        reddedilmeli(() -> new OgrenciIsleri(okul, ogrenci).puanGir(ay, "ogrenci", 100));
    }

    private void kayitlar() throws Exception {
        KayitServisi kayit = new KayitServisi(okul, rektor);
        for (int i = 5; i <= 31; i++) kayit.ogrenciEkle("no" + i, "Öğrenci " + i, "deneme", BigDecimal.TEN);
        kontrol(okul.bul("no30", Ogrenci.class).sube() == 1 && okul.bul("no31", Ogrenci.class).sube() == 2,
                "Yeni şubeye otomatik geçiş");
        kayit.kaydet(new Ogretmen("tarih", "Esra", "deneme", "Tarih", Vardiya.SABAH));
        kontrol(plan.program(rektor, "no31").size() == 5, "İkinci şube programı");
        reddedilmeli(() -> kayit.kaydet(new Ogretmen("tarih", "Ali", "deneme", "Tarih", Vardiya.SABAH)));
        kontrol(okul.dersler.size() == 30, "Hatalı kayıtta programın korunması");
        var yol = Files.createTempFile("okul-test", ".dat");
        try {
            VeriDosyasi dosya = new VeriDosyasi(yol);
            dosya.kaydet(okul);
            Okul tekrar = dosya.oku();
            kontrol(tekrar.giris("veli", OrnekOkul.PAROLA).ogrenci("ogrenci").borc()
                    .equals(new BigDecimal("10999.75")), "Dosyadan bakiye ve hesap bilgisi");
            kontrol(tekrar.randevular.getFirst().ogrenci().equals("ogrenci"), "Dosyadan randevu");
            kontrol(tekrar.sinavlar.size() == 1 && tekrar.dersler.size() == 30, "Dosyadan sınav ve ders");
        } finally {
            Files.deleteIfExists(yol);
        }
    }

    public static void main(String[] args) throws Exception {
        SistemTesti test = new SistemTesti();
        test.rollerVeDersler();
        test.takvim();
        test.finans();
        test.sosyal();
        test.kayitlar();
        System.out.println("OK - " + adet + " test");
    }
}
