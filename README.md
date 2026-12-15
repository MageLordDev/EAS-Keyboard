# EAS Keyboard

**EnderArcane Studio** – Modern Android klavye.

Gboard tarzı özellikler, birebir kopya değil:

- ✅ QWERTY + Semboller
- ✅ Tek el modu
- ✅ Hesap makinesi paneli (çeviri yerine)
- ✅ Kısayollar / kısaltmalar (brb → birazdan dönerim vb.)
- ✅ Sesli yazma (placeholder – SpeechRecognizer eklenecek)
- ✅ Özelleştirme iskeleti (tema, tek el)
- ✅ Plugin arayüzü (Java/Kotlin) – Python (Chaquopy) sonraki aşama
- ✅ Siyah-kırmızı-beyaz tema

## Kurulum (geliştirici)

1. Android Studio ile aç
2. Sync Gradle
3. Run → APK oluştur
4. Telefonda **Ayarlar → Sistem → Diller ve giriş → Ekran klavyesi** → EAS Keyboard’u etkinleştir
5. Bir metin alanına girip klavye seçiciden EAS Keyboard’u seç

## Özellik durumu (v0.1.0-alpha)

| Özellik              | Durum          |
|----------------------|----------------|
| Temel yazma          | ✅ Çalışıyor   |
| Tek el               | ✅             |
| Hesap makinesi       | ✅             |
| Kısayollar           | ✅ Basit       |
| Sesli yazma          | ⏳ Placeholder |
| Tema özelleştirme    | ⏳ Temel       |
| Java plugin          | ⏳ Arayüz hazır|
| Python plugin        | ⏳ Planlandı   |
| Swipe / gesture      | ❌ Sonra       |
| Öneri çubuğu         | ❌ Sonra       |

## Plugin örneği (Java)

```kotlin
class MyPlugin : KeyboardPlugin {
    override val id = "my.plugin"
    override val name = "Örnek Plugin"
    override val version = "1.0"
    override fun onTextCommit(text: String): String {
        return if (text == "merhaba") "Merhaba! 👋" else text
    }
}
```

## Lisans

MIT – EnderArcane Studio
