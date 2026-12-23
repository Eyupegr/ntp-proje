# Okul yönetim sistemi yazılma sırası

15 Aralık 2026 tarihinde yazılan kodların yaklaşık sırası aşağıda. Dosya adlarına tıklayarak kaynak kodu açabilirsin.

Main.java dosyası 9 Aralık'ta zaten vardı. Uygulamayı başlatan kodu 15 Aralık'ta menülerden sonra kaydedildiği için 37. sırada yer alıyor. Aynı anda oluşturulan dosyaların kendi içindeki sırası tahminidir.

| Sıra | Dosya | Tür | Görevi |
| ---: | --- | --- | --- |
| 1 | [OkulHatasi.java](src/okul/OkulHatasi.java) | Sınıf | Geçersiz işlemin hata mesajını taşır. |
| 2 | [Rol.java](src/okul/Rol.java) | enum | Kullanıcı rollerini tanımlar. |
| 3 | [Sifre.java](src/okul/Sifre.java) | Sınıf | Şifrenin özetini oluşturur ve girişte şifreyi doğrular. |
| 4 | [Kisi.java](src/okul/Kisi.java) | Soyut sınıf | Tüm kişilerin ortak özelliklerini tanımlar. |
| 5 | [Maasli.java](src/okul/Maasli.java) | interface | Maaş işlemleri için gereken metotları belirler. |
| 6 | [Para.java](src/okul/Para.java) | Sınıf | Parasal tutarları doğrular ve biçimlendirir. |
| 7 | [Calisan.java](src/okul/Calisan.java) | Soyut sınıf | Çalışanların ortak maaş işlemlerini tanımlar. |
| 8 | [Vardiya.java](src/okul/Vardiya.java) | enum | Sabah ve öğleden sonra çalışma saatlerini belirler. |
| 9 | [Ogretmen.java](src/meslekler/Ogretmen.java) | Sınıf | Öğretmenin branşını ve vardiyasını tutar. |
| 10 | [Ogrenci.java](src/okul/Ogrenci.java) | Sınıf | Şube, okul ücreti ve ödeme bilgilerini tutar. |
| 11 | [Veli.java](src/okul/Veli.java) | Sınıf | Veliyi ilgili öğrenciye bağlar. |
| 12 | [Rektor.java](src/meslekler/Rektor.java) | Sınıf | Rektör rolünü tanımlar. |
| 13 | [Mudur.java](src/meslekler/Mudur.java) | Sınıf | Müdürün rolünü ve başlangıç maaşını belirler. |
| 14 | [MudurYardimcisi.java](src/meslekler/MudurYardimcisi.java) | Sınıf | Müdür yardımcısının rolünü ve başlangıç maaşını belirler. |
| 15 | [Temizlikci.java](src/meslekler/Temizlikci.java) | Sınıf | Temizlik görevlisini temsil eder. |
| 16 | [Guvenlik.java](src/meslekler/Guvenlik.java) | Sınıf | Güvenlik görevlisini temsil eder. |
| 17 | [Memur.java](src/meslekler/Memur.java) | Sınıf | Memuru temsil eder. |
| 18 | [Kantinci.java](src/meslekler/Kantinci.java) | Sınıf | Kantin çalışanını temsil eder. |
| 19 | [Ders.java](src/okul/Ders.java) | Sınıf | Dersin öğretmenini, şubesini, gününü ve saatini tutar. |
| 20 | [Izin.java](src/okul/Izin.java) | Sınıf | Öğretmenin izin talebini, mazeretini ve karar durumunu tutar. |
| 21 | [Randevu.java](src/okul/Randevu.java) | Sınıf | Görüşme saatini ve randevuyu alan öğrenciyi tutar. |
| 22 | [KantinGeliri.java](src/okul/KantinGeliri.java) | Sınıf | Aylık kantin geliri bilgilerini tutar. |
| 23 | [Okul.java](src/okul/Okul.java) | Sınıf | Kişileri, dersleri, izinleri ve randevuları bir arada tutar. |
| 24 | [Oturum.java](src/okul/Oturum.java) | Sınıf | Giriş yapan kişiyi ve yetkilerini kontrol eder. |
| 25 | [KayitServisi.java](src/okul/KayitServisi.java) | Sınıf | Kişi kayıtlarını ve öğrenci ekleme işlemlerini yönetir. |
| 26 | [DersPlani.java](src/okul/DersPlani.java) | Sınıf | Ders programını oluşturur ve öğretmen ihtiyacını hesaplar. |
| 27 | [TakvimServisi.java](src/okul/TakvimServisi.java) | Sınıf | Öğretmen izinleri ve randevular için uygunluk kontrollerini yapar. |
| 28 | [MaliIsler.java](src/okul/MaliIsler.java) | Sınıf | Maaş, ödeme ve kantin işlemlerini yürütür. |
| 29 | [VeriDosyasi.java](src/okul/VeriDosyasi.java) | Sınıf | Okul bilgilerini dosyaya kaydeder ve geri okur. |
| 30 | [OrnekOkul.java](src/okul/OrnekOkul.java) | Sınıf | Örnek kullanıcıları ve görüşme saatlerini oluşturur. |
| 31 | [Girdi.java](src/okul/Girdi.java) | Sınıf | Klavyeden girilen metin, sayı ve tarihleri okur. |
| 32 | [Uygulama.java](src/okul/Uygulama.java) | Sınıf | Okul seçimini ve kullanıcı girişini yönetir. |
| 33 | [AnaMenu.java](src/okul/AnaMenu.java) | Sınıf | Kullanıcının rolüne uygun menüyü açar. |
| 34 | [KayitMenusu.java](src/okul/KayitMenusu.java) | Sınıf | Kayıt ve kişi işlemlerini ekrana getirir. |
| 35 | [TakvimMenusu.java](src/okul/TakvimMenusu.java) | Sınıf | Ders, izin ve randevu seçeneklerini gösterir. |
| 36 | [MaliMenu.java](src/okul/MaliMenu.java) | Sınıf | Maaş, okul ödemeleri ve kantin seçeneklerini gösterir. |
| 37 | [Main.java](src/calistir/Main.java) | Sınıf | Programı başlatır ve Uygulama sınıfının baslat metodunu çağırır. |
| 38 | [SistemTesti.java](src/okul/SistemTesti.java) | Sınıf | Okul sisteminin doğru çalışıp çalışmadığını kontrol eder. |
