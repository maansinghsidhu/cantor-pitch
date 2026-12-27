# CantorPitch: Vokal Perde Laboratuvarı & Konservatuarı

**Gerçek zamanlı şarkı söyleme perde-cent konturu, vibrato telemetrisi & fach aralığı stüdyosu.**

CantorPitch (`com.northfield.cantorpitch`), saf Kotlin, Jetpack Compose ve Material 3 ile oluşturulmuş çevrimdışı öncelikli bir vokal perde monitörü ve konservatuvar entonasyon stüdyosudur. **Velvet Stage & Brass Tuner Conservatory** estetiği etrafında tasarlanan uygulama, kesintisiz kayan 60 FPS piyano rulosu cent kontur şeridini Hilbert vibrato telemetrisi (`4.5–7.5 Hz`), ayarlanabilir insan kulak tolerans koridoru (`±10` ila `±25` cent), düşük gecikmeli referans perde dronu ve interaktif `C1–B7` Fach & Passaggio aralık haritalayıcısı ile birleştirir.

## Temel Özellikler
- **Oktav Atlaması Baskılamalı YIN/pYIN Perde Takipçisi:** Harmonik ürün spektrumu doğrulaması, belted göğüs ve kafa tonlarında oktav hatalarını önler.
- **Savitzky-Golay Yumuşatılmış Cent Kontur & Vibrato Zarfı:** Titrek hammadde ölçer dalgalanmaları olmaksızın canlı vibrato hızı (`Hz`), genişliği (`±cent`) ve düzenlilik telemetrisi.
- **Düşük Gecikmeli Referans Dron & Pratik Serisi Glance Widget'ı:** Dahili harmonik org/pirinç dronu (`432 / 440 / 442 Hz`, Eşit, Saf veya Pisagor temperartürleri), Android Uygulama Kısayolları ve yeniden boyutlandırılabilir Glance ana ekran widget'ı.
- **Tessitura & Fach Haritalayıcısı (`C1–B7`):** En düşük/en yüksek notaları, konfor tessiturasını, ses Fach sınıflandırmasını ve primo/secondo passaggio köprülerini kalibre eder.
- **Pro Konservatuvar Araçları (Play Billing v8):** Firebase AI Logic (`gemini-2.5-flash`) 5 dakikalık vokal ısınma teşhisi, çok cihazlı Cloud Firestore senkronizasyonu ve markalı PDF seçme dosyaları.

## Önce Gizlilik
Temel perde takibi, dron sentezi, aralık haritalama ve yerel pratik kasası, reklam yok ve zorunlu oturum açma yok şartıyla **%100 çevrimdışı** çalışır. Ham mikrofon sesi, cihazda kesinlikle geçici bellekte işlenir ve asla yüklenmez.

## Derleme
```bash
./gradlew assembleDebug
```
