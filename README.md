# Okul Yönetim Sistemi

Java konsol uygulaması • IntelliJ IDEA • NTP dönem projesi

## Açılış ve okul seçimi

ZIP’i açmak için parola gerekmez. Örnek okulu ilk çalıştırmada **1** seçerek oluşturun. Uygulama girişinde kullanıcı kodu olarak `rektor`, şifre olarak `okul26` yazın.

1. GitHub’da **Code → Download ZIP** ile projeyi indirin ve ZIP’i çıkarın. IntelliJ IDEA’da **File → Open** ile içinde `src` klasörü ve `ntp-proje.iml` dosyası bulunan klasörü açın. Proje OpenJDK 27 ile çalıştırıldı. Harici kütüphane gerekmez.
2. `src/calistir/Main.java` içindeki yeşil çalıştırma düğmesine basın. Girdileri **Run** paneline yazıp Enter'a basın.
3. Her açılışta **1** yeni bir örnek okul, **2** yeni bir boş okul oluşturur. Boş okul için kurucu rektörün adını, soyadını ve en az altı karakterli şifresini girin. Kayıttan sonra rektör menüsü doğrudan açılır.
4. **3** kayıtlı okulu açar. Tek kayıt varsa doğrudan giriş ekranına geçilir. Birden fazla okul varsa rektör adına ve dosya adına bakarak kendi kaydınızı seçin. Kurucu rektör olarak giriş için `rektor` veya kayıtlı adınızı ve soyadınızı yazıp o okula ait şifreyi girin. Diğer kullanıcılar kendi kodlarıyla giriş yapar.
5. **0** ana menüde oturumu kapatır, giriş ekranında okul seçimine döner ve okul seçiminde uygulamayı kapatır. Bir veri girişi sırasında **/** yazarak vazgeçebilirsiniz.

Örnek okulun tüm hesaplarında ilk şifre **okul26**. Bu hesaplar yalnızca gösterim içindir. IntelliJ Run panelinde yazılan şifre ekranda görünebilir. Gerçek kişisel veriler veya başka hesaplarda kullandığınız şifreleri girmeyin.

| Rol | Örnek kullanıcı kodu | Başlıca işlemler |
| --- | --- | --- |
| Rektör | `rektor` | Bütün menüler, yönetici kaydı, kişi bilgisi, şifre, maaş, ders, randevu, izin ve ödeme düzenleme |
| Müdür | `mudur` | Akademik ve mali yönetim, rektör ve müdür dışındaki rollerin kaydı |
| Müdür yardımcısı | `yardimci` | Kayıt sorgusu, dersler, izin ve randevu yönetimi, kendi maaşı |
| Öğretmen | `ntp`, `veri`, `cebir`, `mantik`, `ingilizce`, `istatistik` | Kendi programı, izin talebi, görüşme saati açma, randevular ve maaş |
| Öğrenci | `ogrenci`, `berk`, `cem`, `duru` | Kendi programı, randevu, borç ve ödeme |
| Veli | `veli` | Bağlı olduğu Ada Yılmaz'ın öğrenci hesabıyla ortak program, randevu ve bakiye |
| Kantinci | `kantinci` | Aylık gelir, okul payı, kalan tutar ve maaş |
| Memur, güvenlik, temizlikçi | `memur`, `guvenlik`, `temizlik` | Kendi maaşı ve şifresi |

## Yeni örnek okulun ders programı

Öğrenci veya veli hesabında **1 - Ders programı** seçeneğini açıp bu hafta için **0** girin. Aşağıdaki saatler örnek okulun ilk programıdır.

| Ders | Öğretmen | Kullanıcı kodu | Pzt | Sal | Çar | Per | Cum |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Veri Yapıları ve Algoritmalar | Mert Aslan | `veri` | 09.00 | 10.00 | 11.00 | 12.00 | 08.00 |
| Lineer Cebir | İpek Kılıç | `cebir` | 10.00 | 11.00 | 12.00 | 08.00 | 09.00 |
| Nesne Tabanlı Programlama Temelleri | SUAT UĞURLU | `ntp` | 08.00 | 09.00 | 10.00 | 11.00 | 12.00 |
| Sayısal Mantık Tasarımı | Ege Bulut | `mantik` | 13.00 | 14.00 | 15.00 | 16.00 | 17.00 |
| Mesleki İngilizce | Gül Uçar | `ingilizce` | 14.00 | 15.00 | 16.00 | 17.00 | 13.00 |
| Olasılık ve İstatistik | Elif Demir | `istatistik` | 15.00 | 16.00 | 17.00 | 13.00 | 14.00 |

## Örnek işlemler

- **Gün ve saat seçimi** — 1 Pazartesi, 2 Salı, 3 Çarşamba, 4 Perşembe, 5 Cuma. Günün ardından tam saati yazın. Örneğin salı 12.00 için önce **2**, sonra **12** girin.
- **Görüşme saati açma** — `ntp` hesabında **2 - Randevular** ve **2 - Saat aç** seçeneklerini kullanın. Gün ve saat için en yakın gelecek tarih seçilir. Belirli bir hafta için gün sorulduğunda **0** girip haftayı seçin, sonra günü ve saati yazın.
- **Randevu alma** — `ogrenci` veya `veli` hesabında **2 - Randevular** menüsünde **2** seçeneğini açın. Günü seçin ve listelenen saatlerden birini yazın. Birden fazla eşleşme varsa tarih ve öğretmeni seçin. Yeni örnek okulda gelecek haftanın her iş günü için görüşme saati vardır.
- **İptal ve kapatma** — Randevular menüsünde **1** ile randevuyu iptal edebilirsiniz. Öğretmen **3** ile boş saati kapatabilir. Her iki işlemde de önce günü, ardından saati girin.
- **Ödeme** — `ogrenci` hesabında Okul ödemeleri menüsünden 1'i seçin. 250,50 TL girip **e** ile onaylayın. Velinin ekranında da kalan tutar 11.749,50 TL olur. Bu işlem yerel borç kaydıdır. Banka bağlantısı yoktur.
- **İzin** — `ntp` hesabında gelecek salı için mazeret girin. `rektor` ile Öğretmen izinleri menüsünden talebi onaylayın. Öğrenci programında gelecek haftayı seçin. Salı günkü Nesne Tabanlı Programlama Temelleri dersi izinli görünür.
- **Kantin** — `kantinci` ile aylık gelire 5000 girin. Okulun payı 1.500 TL, kantincinin payı 3.500 TL olur.

## Planlama ve hesaplama kuralları

- Öğrenciler kayıt sırasına göre 30 kişilik şubelere ayrılır. Her şubenin haftalık hedefi 30 derstir. Bir öğretmen hafta içi her gün bir derse, toplam beş derse girer. Öğretmen ihtiyacı, yukarı yuvarlanmış şube sayısının altı katıdır. Örneğin 31 öğrenci için 12 öğretmen gerekir. `DersPlani` içindeki `KAPASITE` ve `SUBE_BASINA` sabitleri yeni bir kurulumdan önce değiştirilebilir.
- İlk altı öğretmen birinci şubeye, sonraki altı ikinci şubeye atanır. Öğretmen eksikse sadece atanmış dersler görünür. Yeni öğretmen eklendiğinde şubenin programı genişler. Sabah dersleri 08.00–12.00, öğleden sonra dersleri 13.00–17.00 arasında tam saatlerde başlar. Görüşmeler için vardiya bitiş saati de seçilebilir.
- Bir vardiya değişikliği randevuyla çakışırsa önce ilgili randevuyu iptal edip boş saati kapatın. Onaylanan izin sadece seçilen tarihe uygulanır ve haftalık şablonu korur. Dolu randevu varken izin onaylanamaz.
- Öğretmen 10.000 TL, müdür yardımcısı 20.000 TL, müdür 30.000 TL başlangıç maaşı alır. Diğer çalışanların maaşı kayıt sırasında girilir. Rektör maaşları düzenleyebilir.
- Tutarları binlik ayırıcı olmadan girin. Kuruş için virgül veya nokta kullanılabilir. Kantin gelirinin %30'u okula ayrılır. Aynı kantinci ve ay için girilen son tutar geçerlidir.
- Tarih biçimi `gg.aa.yyyy`, ay biçimi `yyyy-aa` şeklindedir.

## Kodu takip etme

1. `Main.java` uygulamayı başlatır. `Uygulama.java` okul seçimini ve girişi yapar.
2. `AnaMenu.java` kullanıcının rolüne göre seçenekleri yazar. Her menüde seçim bir tam sayıdır. Örneğin öğrencinin 1 seçimi `case 1:` dalında ders programını açar. `break;` ile o dal biter.
3. `KayitMenusu`, `TakvimMenusu` ve `MaliMenu` ortak işlemleri `AnaMenu` sınıfından alır. `Girdi` sınıfı Scanner ile kullanıcıdan bilgi alır.
4. `DersPlani.hafta` içinde dış döngü beş günü gezer. İç döngü ilk uygun saati bulunca ders ekler ve bir sonraki güne geçilir.
5. `Oturum` erişimi kontrol eder. `VeriDosyasi` kayıtları okur ve yazar. `Sifre` parola doğrulamasını yapar.

## Kodda nesne tabanlı tasarım

| İlke | Projedeki örneği |
| --- | --- |
| Soyutlama ve kalıtım | `Kisi` ve `Calisan` soyut sınıflardır. `Ogretmen` bir çalışandır. `Ogrenci` ve `Veli` doğrudan kişiden türetilir. |
| Arayüz ve çok biçimlilik | `Maasli` maaş sözleşmesini tanımlar. `MaliMenu` farklı çalışanların aylık tutarını aynı arayüz üzerinden okur. |
| Kapsülleme | `Ogrenci` ücret ve ödeme bilgilerini özel alanlarda saklar. `hesapDuzenle` doğrulamadan sonra iki alanı birlikte değiştirir. |
| Metot ezme | Her somut kişi türü `rol()` metodunu kendi rolüne göre uygular. |
| Aşırı yükleme | `Okul.bul` kodla veya kod ve rol ile çağrılır. `Calisan` kurucuları tam lira ve ondalıklı tutar kabul eder. |
| Hata yönetimi | `OkulHatasi` geçersiz işlemi durdurur. `Girdi` sayı ve tarihleri doğrular. `Uygulama` dosya hatalarını bildirir. |

## Veri ve testler

İlk okul çalışma klasöründe `okul.dat` adıyla saklanır. Sonraki okullar `okul-ornek-1.dat` veya `okul-bos-1.dat` gibi ayrı dosyalara kaydedilir. `okul.lock` iki programın aynı veriyi eşzamanlı güncellemesini önler. Şifreler tuzlanmış özet olarak kaydedilir. Diğer veriler şifrelenmez. Dosya yerel eğitim uygulaması içindir. Sadece kendi oluşturduğunuz veri dosyasını kullanın.

Önceki değişikliklerinizle devam etmek için 3 numaralı seçeneği kullanın. Yeni bir örnek okul oluşturmak eski kayıtları etkilemez. ZIP dosyası kişisel verileri ve çalışma kayıtlarını içermez.

`src/okul/SistemTesti.java` içindeki main metodunu çalıştırarak kontrolleri tekrarlayabilirsiniz. Testler kendi örnek okulunu ve geçici veri dosyasını kullanır. Başarılı sonuç **OK - 82 test** mesajıdır.
