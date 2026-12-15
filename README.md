# Okul Yönetim Sistemi

Java konsol uygulaması • IntelliJ IDEA • NTP dönem projesi

## İlk çalıştırma

1. IntelliJ IDEA'da `ntp-proje` klasörünü açın. Proje OpenJDK 27 ile çalıştırıldı. Harici kütüphane gerekmez.
2. `src/Main.java` içindeki yeşil çalıştırma düğmesine basın. Girdileri **Run** paneline yazıp Enter'a basın.
3. **1** örnek okulu oluşturur. **2** boş okul açar. Boş okulun ilk kullanıcı kodu `rektor` olur. Adı ve en az altı karakterli şifreyi siz belirlersiniz.
4. Ana menüde **0** oturumu kapatır. Giriş ekranında **0** uygulamayı kapatır. Bir veri girişi sırasında **/** yazarak vazgeçebilirsiniz.

Örnek okulun tüm hesaplarında ilk şifre **okul26**. Bu hesaplar yalnızca gösterim içindir. IntelliJ Run panelinde yazılan şifre ekranda görünebilir. Gerçek kişisel veriler veya başka hesaplarda kullandığınız şifreleri girmeyin.

| Rol | Örnek kullanıcı kodu | Başlıca işlemler |
| --- | --- | --- |
| Rektör | `rektor` | Bütün menüler, yönetici kaydı, kişi bilgisi, şifre, maaş, ders, randevu, izin, ödeme ve sınav düzenleme |
| Müdür | `mudur` | Akademik ve mali yönetim, rektör ve müdür dışındaki rollerin kaydı |
| Müdür yardımcısı | `yardimci` | Kayıt sorgusu, dersler, izin, randevu, kulüp ve sınav yönetimi, kendi maaşı |
| Öğretmen | `ogretmen`, `turkce`, `fen`, `spor`, `muzik` | Kendi programı, izin talebi, görüşme saati açma, randevular ve maaş |
| Öğrenci | `ogrenci`, `berk`, `cem`, `duru` | Kendi programı, randevu, borç, ödeme, kulüpler ve sınav sonucu |
| Veli | `veli` | Bağlı olduğu Ada Yılmaz'ın öğrenci hesabıyla ortak program, randevu ve bakiye |
| Kantinci | `kantinci` | Aylık gelir, okul payı, kalan tutar ve maaş |
| Memur, güvenlik, temizlikçi | `memur`, `guvenlik`, `temizlik` | Kendi maaşı ve şifresi |

## Kısa deneme

- **Randevu** — `veli` ile giriş yapın. Randevular menüsünde 2'yi seçin. Matematik öğretmeninin gelecek pazartesi için açtığı saatlerden birini alın. Oturumu kapatın. `ogretmen` hesabında seçilen saati ve öğrenciyi kontrol edin.
- **Ödeme** — `ogrenci` hesabında Okul ödemeleri menüsünden 1'i seçin. 250,50 TL girip **e** ile onaylayın. Velinin ekranında da kalan tutar 11.749,50 TL olur. Bu işlem yerel borç kaydıdır. Banka bağlantısı yoktur.
- **İzin** — `ogretmen` hesabında gelecek salı için mazeret girin. `rektor` ile Öğretmen izinleri menüsünden talebi onaylayın. Öğrenci programında gelecek haftayı seçin. Salı günkü matematik dersi izinli görünür.
- **Kantin** — `kantinci` ile aylık gelire 5000 girin. Okulun payı 1.500 TL, kantincinin payı 3.500 TL olur.
- **Kulüp ve sınav** — `rektor` ile Bilim kulübüne yeni bir etkinlik ekleyin. Varsayılan bütçe 2.000 TL'den 3.000 TL'ye çıkar. Bu ayki denemede Berk'in puanını 99 yapın. Ayın öğrencileri listesinde ilk sıraya geçer.

## Planlama ve hesaplama kuralları

- Öğrenciler kayıt sırasına göre 30 kişilik şubelere ayrılır. Her şubenin haftalık hedefi 25 derstir. Bir öğretmen hafta içi her gün bir derse, toplam beş derse girer. Öğretmen ihtiyacı, yukarı yuvarlanmış şube sayısının beş katıdır. Örneğin 31 öğrenci için 10 öğretmen gerekir. `DersPlani` içindeki `KAPASITE` ve `SUBE_BASINA` sabitleri yeni bir kurulumdan önce değiştirilebilir.
- İlk beş öğretmen birinci şubeye, sonraki beş ikinci şubeye atanır. Öğretmen eksikse sadece atanmış dersler görünür. Yeni öğretmen eklendiğinde şubenin programı genişler. Sabah dersleri 08.00–12.00, öğleden sonra dersleri 13.00–17.00 arasında tam saatlerde başlar. Görüşmeler için vardiya bitiş saati de seçilebilir.
- Bir vardiya değişikliği randevuyla çakışırsa önce ilgili randevuyu iptal edip boş saati kapatın. Onaylanan izin sadece seçilen tarihe uygulanır ve haftalık şablonu korur. Dolu randevu varken izin onaylanamaz.
- Öğretmen 10.000 TL, müdür yardımcısı 20.000 TL, müdür 30.000 TL başlangıç maaşı alır. Diğer çalışanların maaşı kayıt sırasında girilir. Rektör maaşları düzenleyebilir.
- Tutarları binlik ayırıcı olmadan girin. Kuruş için virgül veya nokta kullanılabilir. Kantin gelirinin %30'u okula ayrılır. Aynı kantinci ve ay için girilen son tutar geçerlidir.
- Etkinlik başına başlangıç bütçesi 1.000 TL'dir. Yönetim bu tutarı değiştirdiğinde tüm kulüplerin bütçesi yeniden hesaplanır.
- Her ay bir deneme yapılır. Yönetim 0–100 arasında puan girer. En yüksek üç puan gösterilir. Eşitlikte kullanıcı kodu alfabetik öncelik sağlar. Tarih biçimi `gg.aa.yyyy`, ay biçimi `yyyy-aa` şeklindedir.

## Kodda nesne tabanlı tasarım

| İlke | Projedeki örneği |
| --- | --- |
| Soyutlama ve kalıtım | `Kisi` ve `Calisan` soyut sınıflardır. `Ogretmen` bir çalışandır. `Ogrenci` ve `Veli` doğrudan kişiden türetilir. |
| Arayüz ve çok biçimlilik | `Maasli` maaş sözleşmesini tanımlar. `MaliMenu` farklı çalışanların aylık tutarını aynı arayüz üzerinden okur. |
| Kapsülleme | `Ogrenci` ücret ve ödeme bilgilerini özel alanlarda saklar. `hesapDuzenle` doğrulamadan sonra iki alanı birlikte değiştirir. |
| Metot ezme | Her somut kişi türü `rol()` metodunu kendi rolüne göre uygular. |
| Aşırı yükleme | `Okul.bul` kodla veya kod ve sınıf tipiyle çağrılır. `Calisan` kurucuları tam lira ve ondalıklı tutar kabul eder. |
| Hata yönetimi | `OkulHatasi` geçersiz işlemi durdurur. `Girdi` sayı ve tarihleri doğrular. `Uygulama` dosya hatalarını bildirir. |

## Veri ve testler

Veriler çalışma klasöründeki `okul.dat` dosyasına yazılır. `okul.lock` iki programın aynı veriyi eşzamanlı güncellemesini önler. Şifreler tuzlanmış özet olarak kaydedilir. Diğer veriler şifrelenmez. Dosya yerel eğitim uygulaması içindir. Sadece kendi oluşturduğunuz veri dosyasını kullanın.

Başka bir kurulum denemek için uygulamayı kapatın ve `okul.dat` dosyasını farklı bir adla yedekleyin. Sonraki açılışta kurulum menüsü tekrar gelir. ZIP dosyası kişisel verileri ve çalışma kayıtlarını içermez.

`src/okul/SistemTesti.java` içindeki main metodunu çalıştırarak kontrolleri tekrarlayabilirsiniz. Testler kendi örnek okulunu ve geçici veri dosyasını kullanır. Başarılı sonuç **OK - 64 test** mesajıdır.
