# Minik Ajandam — Test Özet Raporu (Test Summary Report)

## 1. Yürütme Özeti

| Metrik | Değer |
| :--- | :--- |
| **Test Edilen Uygulama** | Minik Ajandam Web & Supabase API |
| **Toplam Test Senaryosu** | 11 |
| **Geçen / Kalan / Atlanan** | 11 Geçti / 0 Kaldı / 0 Atlandı |
| **Başarı Oranı (Pass Rate)** | %100 |
| **Ortalama Koşum Süresi** | ~53 sn (Yerel) / ~1 dk 45 sn (GitHub Actions CI) |
| **Yayına Çıkış Kararı** | **GO (Yayına Hazır)** |

## 2. Katman Bazlı Test Dağılımı

| Test Sınıfı | Katman | Etiket (`@Tag`) | Senaryo Sayısı | Durum |
| :--- | :--- | :--- | :---: | :---: |
| `LoginTest` | UI (Playwright) | `ui`, `smoke`, `regression` | 3 | Geçti |
| `AgendaTest` | UI (Playwright) | `ui`, `smoke`, `regression` | 3 | Geçti |
| `AuthApiTest` | API (REST Assured) | `api`, `smoke` | 2 | Geçti |
| `AgendaApiTest` | API (REST Assured) | `api`, `smoke` | 2 | Geçti |
| `HybridUiApiTest` | Hibrit (UI + API) | `ui`, `regression` | 1 | Geçti |

## 3. Kapsanan Kritik İş Akışları

* **Kimlik Doğrulama ve Güvenlik:** Geçerli/hatalı giriş akışları, oturum sonlandırma (Logout) sonrası kalıcılık kontrolü, geçerli JWT token üretimi (`200 OK`) ve geçersiz token ile yetkisiz veri erişiminin engellenmesi (`401 Unauthorized`).
* **Ajanda İşlevselliği:** Görev ekleme ve sayfa yenileme sonrası veritabanı kalıcılığı, boş görev girişinin engellenmesi, görev tamamlama ve su sayacı güncelleme kontrolleri.
* **Veri Tutarlılığı (Hibrit):** Arayüz üzerinden oluşturulan kaydın Supabase REST API yanıtında anlık doğrulanması ve test sonrası otomatik temizlik (test izolasyonu).

## 4. Altyapı ve Ortam Doğrulamaları

* **Katmanlı CI/CD Akışı:** GitHub Actions üzerinde önce hızlı API Smoke testleri (`-Dgroups=api`) koşulmakta, yalnızca bu aşama geçtiğinde Playwright Chromium kurularak tam UI + API regresyon paketi tetiklenmektedir.
* **Çapraz Ortam Kararlılığı:** Yerel (Windows) ve CI (Ubuntu) ortamları arasındaki REST Assured `401` yanıt/istisna davranış farkı ve IPv6/IPv4 DNS çözümleme kararlılığı (`-Djava.net.preferIPv4Stack=true`) giderilerek testlerin her iki ortamda da deterministik çalışması sağlanmıştır.
* **Raporlama ve Kanıt:** Her CI koşumu sonunda Allure HTML raporu `artifact` olarak arşivlenmekte; olası UI hatalarında ekran görüntüsü otomatik olarak rapora eklenmektedir.