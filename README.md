# EAS Keyboard

**EnderArcane Studio** – Modern Android klavye (Gboard tarzı, birebir kopya değil).

## Özellikler

## İndirme (APK)

**Güncel: v0.2.0** – Rakam satırı + toolbar + tema  
[EAS-Keyboard-0.2.0-debug.apk](dist/EAS-Keyboard-0.2.0-debug.apk) (~6.1 MB)

Kurulum: APK kur → Ayarlar → Ekran klavyesi → EAS Keyboard etkinleştir → seç.

Yeni özellikler:
- Üstte sürekli **rakam satırı** (1-0)
- Üst toolbar: emoji · panoya · **tema** · tek el · hesap
- 🌐 / TR·EN ile dil etiketi
- Uzun basınca Türkçe karakter (ç ğ ı ö ş ü)
- Koyu / açık tema geçişi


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