# Minik Ajandam — UI, API & Hybrid QA Test Automation Framework

![Minik Ajandam QA Pipeline](https://github.com/gulseren44/qa-ui-api-automation/actions/workflows/ci-tests.yml/badge.svg)

Canlı olarak çalışan **Minik Ajandam** web uygulaması ve Supabase arka ucu için geliştirilmiş; **Page Object Model (POM)** mimarisine sahip uçtan uca **UI, API ve Hibrit** test otomasyon çatısıdır.

## Teknoloji Yığını

| Katman | Teknoloji |
| :--- | :--- |
| Dil & Derleme | Java 21, Maven |
| Test Çatısı | JUnit 5 (`@Tag`, `TestWatcher`) |
| UI Otomasyonu | Playwright (Chromium) |
| API Otomasyonu | REST Assured, Hamcrest |
| Raporlama | Allure Report (hata anında otomatik ekran görüntüsü ekli) |
| CI/CD | GitHub Actions (Katmanlı Smoke + Regresyon) |

## Test Kapsamı (11/11 Geçti)

* **UI Testleri (6):** Başarılı/hatalı giriş, oturum sonlandırma (Logout) ve yenileme kalıcılığı, görev ekleme/kalıcılık, boş görev doğrulaması, görev tamamlama ve su sayacı kontrolü.
* **API Testleri (4):** Geçerli/hatalı kimlik bilgileriyle token alma, geçerli token ile günlük ajanda verisi çekme (`200 OK`), geçersiz token ile yetkisiz erişim reddi (`401 Unauthorized`).
* **Hibrit UI + API Testi (1):** Arayüzden eklenen görevin veritabanı/API yanıtında anlık doğrulanması ve test sonrası otomatik veri temizliği.

## Proje Yapısı

```text
qa-ui-api-automation
├── .github/workflows/ci-tests.yml   # Katmanlı GitHub Actions CI/CD hattı
├── docs/
│   ├── test-plan.md                 # Test planı ve risk matrisi
│   ├── test-summary-report.md       # Test özet raporu ve metrikler
│   ├── bug-report-template.md       # Standart hata raporu şablonu
│   └── images/                      # Allure ve CI ekran görüntüleri
└── src/test/
    ├── java/
    │   ├── base/                    # BaseTest (Playwright yaşam döngüsü + screenshot)
    │   ├── config/                  # ConfigReader (ENV + properties desteği)
    │   ├── pages/                   # LoginPage, AgendaPage (POM)
    │   └── tests/                   # UI, API ve Hibrit test sınıfları
    └── resources/
        └── config.example.properties