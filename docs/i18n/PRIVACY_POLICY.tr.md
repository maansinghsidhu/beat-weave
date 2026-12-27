# Gizlilik Politikası — BeatWeave

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Uygulama:** BeatWeave (`com.northfield.beatweave`)  
**Destek İletişimi:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. Çevrimdışı Öncelikli Mimari ve Zorunlu Hesap Yok
BeatWeave, varsayılan olarak **%100 çevrimdışı** çalışacak şekilde tasarlanmıştır. Romanlarınız, Blake Snyder ritim kartlarınız, karakter ilişki grafikleriniz, kelime sprinti zamanlayıcılarınız ve yazma serileriniz, cihazınızdaki yerel bir Room SQLite veritabanında ve Jetpack DataStore tercihlerinde yerel olarak depolanır. BeatWeave **zorunlu hesap oluşturulmasını gerektirmez** ve **hiçbir üçüncü taraf reklamı göstermez**.

## 2. İzin Politikası
BeatWeave **sıfır hassas çalışma zamanı izni** ister (konum, mikrofon, kişiler veya kalıcı depolama izni yoktur). Fiziksel bir indeks kartını taramayı veya bir el yazması dosyasını içe/dışa aktarmayı seçtiğinizde, BeatWeave izinsiz sistem Fotoğraf Seçici (`PickVisualMedia`) ve Depolama Erişim Çerçevesi (`OpenDocument` / `FileProvider`) kullanır, böylece yalnızca açıkça seçtiğiniz tam dosya veya görüntüye erişilir.

## 3. İsteğe Bağlı Google ile Oturum Açma ve Bulut Senkronizasyonu (Pro)
**Studio Vault** içinde isteğe bağlı olarak Google ile oturum açarsanız, BeatWeave hesabınızı doğrulamak ve hikaye kayıtlarınızı (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, tercihler ve yapay zeka denetim özetleri) özel kullanıcı yolunuz `/users/{uid}/` altında kiracı yalıtımlı bir Cloud Firestore veritabanına (`beat-weave`) senkronize etmek için Google Credential Manager ve Firebase Authentication (Identity Platform kiracısı `beat-weave-kc2dx`) kullanır. İstediğiniz zaman oturumu kapatabilir veya çevrimdışı devam edebilirsiniz.

## 4. İsteğe Bağlı Gemini 2.5 Flash Süreklilik Denetçisi (Pro)
**Run Beat-Gap Audit** veya **Scan Index Card** komutunu açıkça çalıştırdığınızda, BeatWeave süreklilik teşhisleri döndürmek veya kartınızı dönüştürmek amacıyla mevcut ritim sayfası JSON'unuzu veya seçilen indeks kartı görüntüsünü Google'ın Firebase AI Logic (`gemini-2.5-flash`) bileşenine gönderir. Çevrimdışı veya yapılandırılmamış durumdayken BeatWeave, veri aktarmadan cihaz üzerinde belirleyici yerel yapısal teşhisler çalıştırır.

## 5. Google Play Faturalandırma
İsteğe bağlı abonelikler (`beatweave_pro_monthly`, `beatweave_pro_yearly`) ve ömür boyu kilit açma (`beatweave_pro_lifetime`) yalnızca Google Play Faturalandırma tarafından işlenir. Northfield Software LTD, ödeme kartı bilgilerinizi asla almaz veya saklamaz.

## 6. Veri Saklama ve Silme
Yerel hikaye verileri, bir projeyi silene veya uygulamayı kaldırana kadar cihazınızda kalır. İsteğe bağlı bulut senkronizasyonlu Firestore kayıtlarının silinmesini talep etmek için `maanindersinghsidhu@gmail.com` adresine başvurun.
