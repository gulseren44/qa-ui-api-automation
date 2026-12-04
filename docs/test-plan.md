# Test Planı — Minik Ajandam

## 1. Amaç ve Hedef Uygulama
Bu doküman, **Minik Ajandam** web uygulamasının kullanıcı arayüzü (UI) ve arka plan (API) akışlarını test etmek amacıyla hazırlanmıştır.
- **Hedef Uygulama:** Minik Ajandam
- **Test Ortamı:** Canlı / Test Web URL ve API uç noktaları (`token`, `agenda_days`)
- **Otomasyon Yığını:** Java 21, JUnit 5, Playwright (UI), REST Assured (API), Maven

## 2. Kapsam
### Kapsam İçi (In Scope)
- Kullanıcı girişi (`E-posta`, `Şifre`, `Giriş Yap`) ve kimlik doğrulama (`token`) akışı
- Gün seçimi (`<`, `>`, `Bugün`) ve tarihe (`entry_date`) göre ajanda verilerinin yüklenmesi
- `Yapılacaklar`, `Öncelikler`, `Randevular` ve `Market listesi` öğe ekleme/işaretleme akışları
- `İçilen su` sayacı, `Günün ruh hali`, `Okunan kitap`, `Uyku takip çizelgesi`, `Ekran süresi` ve gün sonu notu alanları
- Negatif giriş denemeleri, boş/sınır değer kontrolleri ve yetkisiz API erişim denemeleri

### Kapsam Dışı (Out of Scope)
- Ödeme altyapısı veya üçüncü parti reklam/analitik sağlayıcıların iç kodları
- Yük/stres performans testleri (bu aşamada fonksiyonel UI ve API testleri hedeflenmektedir)

## 3. Senaryo ve Risk Matrisi
| ID | Senaryo | Katman | Tür | Öncelik | Durum | Beklenen Sonuç |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-01 | Geçerli e-posta ve şifre ile giriş | UI + API | Pozitif (Smoke) | Yüksek | Otomatize Edildi (UI + API) | Giriş başarılı olur, token döner ve ajanda ekranı açılır |
| TC-02 | Hatalı şifre veya geçersiz giriş bilgisi | UI + API | Negatif | Yüksek | Otomatize Edildi (UI + API) | Giriş reddedilir, uyarı/hata mesajı görünür ve erişim verilmez |
| TC-03 | Tarih değiştirme ve `entry_date` verisi | UI + API | Pozitif (Smoke) | Yüksek | Kısmi (API Otomatize) | Seçilen güne ait kayıtlar yüklenir (`200`) |
| TC-04 | Görev / öncelik / randevu / market maddesi ekleme | UI + API | Pozitif (Regression) | Yüksek | Otomatize Edildi (UI) | Yeni madde listeye eklenir ve sayfa yenilenince kalır |
| TC-05 | Görev tamamlama ve `İçilen su` sayacı | UI | Pozitif (Regression) | Orta | Otomatize Edildi (UI) | Seçim ve bardak sayacı güncellenir |
| TC-06 | Kitap, uyku, ekran süresi ve gün notu kaydı | UI + API | Pozitif (Regression) | Orta | Planlandı | Girilen alanlar kaydedilir ve ilgili günde korunur |
| TC-07 | Boş veya sadece boşluk ile madde ekleme | UI | Negatif / Sınır | Orta | Otomatize Edildi (UI) | Boş kayıt eklenmemeli veya uygun kontrol çalışmalıdır |
| TC-08 | Sayısal alanlarda sınır/geçersiz değerler | UI + Sınır | Sınır Değer | Orta | Planlandı | Negatif/mantıksız/geçersiz değerler beklenen şekilde ele alınır |
| TC-09 | Token/yetki olmadan `agenda_days` isteği | API | Negatif (Güvenlik) | Yüksek | Otomatize Edildi (API) | Yetkisiz istek reddedilir (`401`/`403`) |

## 4. Test Verisi ve Temizlik Kuralları
- Testler için ayrı bir test kullanıcı hesabı kullanılmalıdır.
- Test sırasında eklenen deneme görev/not verileri, sonraki testleri kirletmemesi için temizlenmeli veya izole bir test tarihinde çalıştırılmalıdır.