# EAS Keyboard

**EnderArcane Studio** – Modern Android klavye (Gboard tarzı, birebir kopya değil).

## Özellikler

## İndirme (APK)

**Hazır debug APK:**  
[EAS-Keyboard-0.1.0-debug.apk](dist/EAS-Keyboard-0.1.0-debug.apk) (~6.1 MB)

Kurulum:
1. APK’yı telefona indir
2. Bilinmeyen kaynaklardan yüklemeye izin ver
3. Kur
4. **Ayarlar → Sistem → Diller ve giriş → Ekran klavyesi** → EAS Keyboard etkinleştir
5. Metin alanına girip klavye seçiciden seç

> Debug sürümüdür. Release imzalı APK sonraki build’de eklenecek.



| Özellik | Durum |
|---------|-------|
| QWERTY + Semboller | ✅ |
| Türkçe karakterler (₺, ğ, ü, ş, ı, ö, ç long-press hazır iskelet) | ✅ Temel |
| Hesap makinesi paneli (🧮 tuşu – çeviri yerine) | ✅ |
| Tek el modu | ✅ |
| Kısayollar / kısaltmalar | ✅ |
| **Java/Kotlin Plugin sistemi** | ✅ Çalışıyor |
| Örnek pluginler (sa→Selam, nbr→Naber, //upper) | ✅ |
| Python plugin (Chaquopy) | ⏳ Sonraki |
| Sesli yazma | ⏳ Placeholder |
| Swipe / gesture typing | ❌ Planlandı |
| Öneri çubuğu | ❌ Planlandı |
| Tema (Siyah-Kırmızı-Beyaz) | ✅ |

## Kurulum

1. Android Studio ile projeyi aç
2. Sync Gradle → Run (veya Build → Build APK)
3. Telefona yükle
4. **Ayarlar → Sistem → Diller ve giriş → Ekran klavyesi** → **EAS Keyboard** etkinleştir
5. Herhangi bir metin alanına gir → klavye seçiciden **EAS Keyboard** seç

## Hesap Makinesi

Klavye altındaki **🧮** tuşuna bas.  
Panel açılır → işlem yap → **=** ile sonucu metne basar.

## Plugin Sistemi (Java)

`KeyboardPlugin` arayüzünü implement et:

```kotlin
class MyPlugin : KeyboardPlugin {
    override val id = "com.ornek.plugin"
    override val name = "Benim Plugin"
    override val version = "1.0"

    override fun onTextCommit(text: String): String {
        return if (text == "selam") "Merhaba! 👋" else text
    }

    override fun getSuggestions(composing: String): List<String> = emptyList()
}
```

`PluginManager.init()` içinde kayıt et veya ileride dosyadan yükle.

### Gömülü örnekler
- `sa` → `Selam! `
- `nbr` → `Naber? `
- `//upper merhaba` → `MERHABA`

## Python Plugin (plan)

Chaquopy ile Python interpreter gömülecek.  
`.py` dosyaları `plugins/` klasöründen yüklenecek.

## Geliştirme

```bash
git clone https://github.com/MageLordDev/EAS-Keyboard.git
# Android Studio ile aç
```

minSdk 26 · targetSdk 35 · Kotlin

## Lisans

MIT © EnderArcane Studio