# Gizlilik Politikası — CantorPitch

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, UK  
**İletişim:** maanindersinghsidhu@gmail.com  

## 1. Yerel Öncelikli Ses İşleme
CantorPitch, Android\'in `RECORD_AUDIO` iznini yalnızca Perde Laboratuvarı içinde **Canlı Mikrofon** modunu etkinleştirdiğinizde kullanır. Ses tamponları, YIN perde ve vibrato hesaplaması için cihazınızdaki geçici bellekte kesinlikle işlenir. **Ham mikrofon sesi asla bulut depolama alanına kaydedilmez, satılmaz veya üçüncü taraflara aktarılmaz.**

## 2. Yerel Veri Depolama
Kaydedilen pratik kayıtları, vokal aralığı profilleri ve akort tercihleri Room ve Jetpack DataStore kullanılarak cihazınızda yerel olarak saklanır. Kayıtları istediğiniz zaman dışa aktarabilir veya silebilirsiniz.

## 3. İsteğe Bağlı Bulut Senkronizasyonu & YZ Vokal Koçu (Pro)
- **Google ile Oturum Açma & Cloud Firestore:** Kesinlikle isteğe bağlıdır. Google Credential Manager aracılığıyla oturum açmayı seçtiğinizde profiliniz, pratik kayıtlarınız ve stüdyo tercihikleriniz, çok kiracılı Firebase Kimlik Doğrulama ve adlandırılmış Cloud Firestore kasamız (`cantor-pitch`) içindeki sahip kapsamlı hesabınızla senkronize edilir.
- **Firebase AI Logic (`gemini-2.5-flash`):** Bir YZ ısınma teşhisi talep ettiğinizde, 5 dakikalık egzersizinizi üretmek için yalnızca yapılandırılmış sayısal telemetri özetleri (nota adları, cent kararlılık yüzdeleri, vibrato hızı/genişliği ve sınıflandırılmış Fach) gönderilir. Hiçbir ham ses aktarılmaz.
- **Google Play Billing:** Abonelikler ve ömür boyu satın alımlar doğrudan Google Play tarafından işlenir. Northfield Software LTD ödeme kartı numaralarını toplamaz veya saklamaz.

## 4. Veri Silme & İletişim
Oturumu kapatabilir, uygulamadaki yerel kayıtları silebilir veya isteğe bağlı bulut senkronize kayıtların silinmesini `maanindersinghsidhu@gmail.com` adresine e-posta göndererek talep edebilirsiniz.
