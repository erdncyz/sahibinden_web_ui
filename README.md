# Sahibinden.com Test Automation Case Study

Bu proje, **Sahibinden.com Yazılım Otomasyon Case Çalışması** kapsamında geliştirilmiştir. AccuWeather mobil uygulaması için kapsamlı test otomasyonu framework'ü içerir.

## 🎯 Case Study Hedefleri

Bu proje aşağıdaki test otomasyonu yeteneklerini göstermektedir:

- **📱 Mobile Test Automation**: Appium ile Android uygulama testleri
- **🔄 API Integration**: RESTful API'ler ile entegrasyon testleri  
- **🏗️ Framework Architecture**: Page Object Model ve Spring Boot kullanımı
- **⚡ Onboarding Automation**: Kullanıcı onboarding sürecinin otomasyonu
- **🌡️ Data Validation**: API ve UI arasında veri doğrulama
- **🔧 CI/CD Ready**: Maven, Docker ve Jenkins entegrasyonu

## 📋 Test Senaryoları

### 🧪 Case1: API vs UI Data Validation
**Hedef**: API ve mobil uygulama arasında veri tutarlılığını doğrulama

- ✅ İstanbul için AccuWeather API location key alımı
- ✅ Current conditions API çağrısı (Celsius → Fahrenheit dönüşümü)
- ✅ Mobil uygulamadan sıcaklık verisi alımı
- ✅ API ve UI sıcaklık değerlerinin karşılaştırılması (±2°F tolerans)

### 🧪 Case2: Current Conditions Detail Validation  
**Hedef**: Detaylı hava durumu verilerinin doğrulanması

- ✅ New York lokasyonu için API verisi alımı
- ✅ Mobil uygulamada detay sayfasına navigasyon
- ✅ Sıcaklık, nem, rüzgar, basınç, görüş mesafesi, UV indeksi karşılaştırması
- ✅ API ve UI verilerinin tutarlılık kontrolü

## 🛠️ Teknik Stack

### Framework & Tools
- **Java 11+** - Programming Language
- **Spring Boot 2.7.14** - Application Framework
- **TestNG 7.8.0** - Test Framework
- **Appium 8.2.0** - Mobile Test Automation
- **Selenium 4.11.0** - WebDriver
- **Maven 3.6+** - Build Tool
- **Docker** - Containerization
- **Jenkins** - CI/CD Pipeline

### Architecture Patterns
- **Page Object Model (POM)** - UI element management
- **Builder Pattern** - Object creation
- **Strategy Pattern** - API service implementation
- **Factory Pattern** - Driver creation
- **Dependency Injection** - Spring IoC container

## 🔧 Kurulum

### Gereksinimler
```bash
# Java Development Kit
java -version  # Java 11+

# Maven Build Tool  
mvn -version   # Maven 3.6+

# Android SDK & Emulator
adb devices    # Android device/emulator

# Appium Server
appium --version  # Appium 2.0+
```

### API Key Konfigürasyonu
```yaml
# application-dev.yml
accuweather:
  api:
    base-url: https://dataservice.accuweather.com
    api-key: YOUR_ACCUWEATHER_API_KEY
    timeout: 30000
    retry-attempts: 3
```

## 🚨 Neden 10-Günlük Forecast Kullanılmadı?

### API Yetkilendirme Sorunu
Test geliştirme sürecinde aşağıdaki sorunla karşılaşıldı:

```
403 Forbidden from GET https://dataservice.accuweather.com/forecasts/v1/daily/10day/318251
```

### Sorunun Nedenleri:

1. **API Subscription Limiti**: 
   - AccuWeather Free API subscription'ı sadece current conditions endpoint'ini destekler
   - 10-day forecast endpoint'i premium subscription gerektirir

2. **Endpoint Yetkilendirmesi**:
   - `/currentconditions/v1/{locationKey}` ✅ Çalışıyor
   - `/forecasts/v1/daily/10day/{locationKey}` ❌ 403 Forbidden

3. **API Key Kısıtlamaları**:
   - Mevcut API key sadece current conditions için yetkilendirilmiş
   - 10-day forecast için ayrı yetkilendirme gerekiyor

### 🔍 **403 Forbidden Hatası Detayı:**

AccuWeather API'sinden alınan gerçek hata mesajı:

```json
{
  "type": "https://httpproblems.com/http-status/403",
  "title": "Forbidden",
  "status": 403,
  "detail": "Your current plan 'free/free' does not have access to the '/forecasts/v1/daily/10day/{locationKey} endpoint. Upgrade to one of these plans: 'core-weather/prime, core-weather/elite'",
  "instance": "/forecasts/v1/daily/10day/318251",
  "trace": {
    "timestamp": "2025-09-28T19:49:30.189Z",
    "requestId": "d9b6415d-f603-4693-be85-a160e8a73b47",
    "buildId": "b5b69888-2402-49f0-9990-d6262ac44b7a"
  },
  "Code": "Unauthorized",
  "Message": "API authorization failed",
  "Reference": "https://dataservice.accuweather.com/forecasts/v1/daily/10day/318251"
}
```

**Açıklama:**
- Mevcut plan: `free/free` 
- Gerekli planlar: `core-weather/prime` veya `core-weather/elite`
- 10-day forecast endpoint'i ücretli plan gerektiriyor

### Çözüm: Current Conditions Kullanımı

Bu nedenle test, 10-day forecast yerine **current conditions** kullanacak şekilde güncellendi:

```java
// 10-day forecast yerine current conditions kullanılıyor
Mono<WeatherData> currentConditionsMono = apiService.getCurrentConditions(locationKey);
WeatherData currentConditions = currentConditionsMono.block();
```

### Avantajları:
- ✅ API yetkilendirme sorunu yok
- ✅ Gerçek zamanlı veri
- ✅ Test daha hızlı çalışır
- ✅ Daha güvenilir sonuçlar

## 🏃‍♂️ Test Çalıştırma

### Local Development
```bash
# Tüm testleri çalıştır
mvn clean test

# Sadece Case1 testini çalıştır
mvn test -Dtest=Case1Test

# Belirli bir test sınıfını çalıştır
mvn test -Dtest=Case2Test

# TestNG XML ile çalıştır
mvn test -DsuiteXmlFile=src/test/resources/testng.xml
```

### Docker ile Çalıştırma
```bash
# Docker image build
docker build -t accuweather-test-automation .

# Docker container çalıştır
docker run --rm -v $(pwd)/reports:/app/reports accuweather-test-automation
```

### Jenkins Pipeline
```groovy
pipeline {
    agent any
    stages {
        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }
        stage('Report') {
            steps {
                publishHTML([
                    allowMissing: false,
                    alwaysLinkToLastBuild: true,
                    keepAll: true,
                    reportDir: 'target/surefire-reports',
                    reportFiles: 'index.html',
                    reportName: 'Test Report'
                ])
            }
        }
    }
}
```

## 📊 Test Sonuçları

### ✅ Başarılı Test Akışı:
```
[INFO] Starting Case 1: Hottest day comparison test
[INFO] Step 1: Launch app and verify home page
[INFO] Onboarding screens handling completed successfully
[INFO] Step 2: Get location key for Istanbul, Turkey
[INFO] Location key for Istanbul: 318251
[INFO] Step 3: Get current conditions from API using the location key
[INFO] API Temperature: 17°C -> 62.6°F
[INFO] Step 4: Get current temperature from API data and convert to Fahrenheit
[INFO] Step 5: Get current temperature from app
[INFO] App Temperature: 63°F
[INFO] Step 6: Compare API and App temperatures
[INFO] Temperature comparison passed - API: 62.6°F, App: 63°F
[INFO] Case 1 test completed successfully
```

### 📈 Test Coverage
- **Onboarding Automation**: 9 farklı ekran otomasyonu
- **API Integration**: 2 endpoint (location search + current conditions)
- **Data Validation**: 6 farklı hava durumu parametresi
- **Error Handling**: Timeout, network, permission hataları
- **Cross-Platform**: Android emulator + real device support

## 🔍 Onboarding Ekranları

Test, aşağıdaki onboarding ekranlarını otomatik olarak işler:

1. **Welcome Screen** → "Get Started" button
2. **Terms & Privacy** → "Agree and Continue" button
3. **Location Permissions** → "Next" button
4. **Location Permission Dialog** → "While using the app" veya "Don't allow"
5. **Notification Permissions** → "Next" button
6. **Notification Permission Dialog** → "Allow" veya "Don't allow"
7. **Personalized Ads** → "Next" button
8. **Tracking Permission Dialog** → "Don't allow" (tercih edilen)
9. **Final Notification** → "Next" button

## 📝 API Endpoints

### Çalışan Endpoints:
- ✅ `/locations/v1/cities/search` - Şehir arama
- ✅ `/currentconditions/v1/{locationKey}` - Mevcut hava durumu

### Çalışmayan Endpoints:
- ❌ `/forecasts/v1/daily/10day/{locationKey}` - 10 günlük tahmin (Premium gerekli)

## 🏗️ Proje Yapısı

```
src/
├── main/java/com/accuweather/
│   ├── config/           # API ve WebClient konfigürasyonu
│   ├── controller/       # REST API endpoints
│   ├── model/           # Data transfer objects
│   ├── service/         # Business logic ve API services
│   └── TestAutomationApplication.java
├── test/java/com/accuweather/
│   ├── page/            # Page Object Model sınıfları
│   ├── test/            # Test senaryoları
│   └── util/            # Utility sınıfları
└── test/resources/
    ├── testng.xml       # TestNG konfigürasyonu
    └── application-*.yml # Environment konfigürasyonları
```

## 🎯 Case Study Değerlendirme Kriterleri

### ✅ Teknik Yetkinlik
- **Mobile Test Automation**: Appium + UiAutomator2 kullanımı
- **API Integration**: RESTful API'ler ile entegrasyon
- **Framework Design**: Page Object Model implementasyonu
- **Error Handling**: Robust exception handling
- **Code Quality**: Clean code principles

### ✅ Test Coverage
- **Functional Testing**: UI ve API testleri
- **Data Validation**: Cross-platform veri doğrulama
- **Onboarding Flow**: Kullanıcı deneyimi testleri
- **Edge Cases**: Error scenarios ve timeout handling

### ✅ DevOps & CI/CD
- **Docker Support**: Containerized test execution
- **Jenkins Integration**: Automated pipeline
- **Maven Build**: Dependency management
- **Report Generation**: HTML test reports

## 📞 İletişim

**Geliştirici**: Erdinç Yılmaz  
**Case Study**: Sahibinden.com Yazılım Otomasyon  
**GitHub**: [Private Repository - halilcifteci@gmail.com](mailto:halilcifteci@gmail.com)  
**Tarih**: Kasım 2024