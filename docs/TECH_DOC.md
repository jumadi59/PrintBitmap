# PrintBitmap Technical Documentation

PrintBitmap adalah Android library untuk membuat receipt dalam bentuk `Bitmap`. Library ini cocok dipakai ketika aplikasi perlu membangun tampilan struk pembayaran, settlement, invoice, atau bukti transaksi terlebih dahulu sebagai gambar, lalu gambar tersebut dikirim ke SDK printer thermal, Bluetooth printer, POS printer, atau ditampilkan sebagai preview di aplikasi.

Output utama library adalah `android.graphics.Bitmap`, sehingga PrintBitmap tidak bergantung langsung pada merek printer tertentu.

## Ringkasan

- Platform: Android
- Bahasa: Kotlin
- Minimum SDK: 19
- Target SDK module: 33
- Output: `Bitmap`
- Distribusi: JitPack atau AAR lokal
- Package utama: `com.lib.print`

## Instalasi

Tambahkan repository JitPack pada `settings.gradle`:

```gradle
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url "https://jitpack.io" }
    }
}
```

Tambahkan dependency:

```gradle
dependencies {
    implementation "com.github.jumadi59:PrintBitmap:x.x.x"
}
```

Untuk build lokal dari repository ini, module library berada di:

```text
PrintBitmap/
```

## Konsep Kerja

PrintBitmap membangun receipt dengan alur berikut:

1. Aplikasi membuat instance `Print`.
2. Aplikasi menambahkan item receipt, seperti teks, gambar, layout kolom, garis, dan jarak kosong.
3. `Print.build(paperWidth)` menghitung ukuran setiap item.
4. Library membuat `Bitmap` putih dengan lebar sesuai `paperWidth`.
5. Semua item digambar berurutan ke `Canvas`.
6. Bitmap hasil build dikembalikan ke aplikasi.

Contoh alur singkat:

```kotlin
val bitmap = Print()
    .config(scale = 2f, defaultFont = font(R.font.inconsolata))
    .add(PrintText("TOKO JAYA", align = Align.CENTER, fontStyle = FontStyle.BOLD))
    .add(PrintText("Jl Gatot Subroto Kav 12", align = Align.CENTER))
    .feed()
    .singleLine()
    .add(PrintText("TOTAL", FontSize.LARGE, fontStyle = FontStyle.BOLD))
    .add(PrintText("RP. 200.000", FontSize.LARGE, align = Align.RIGHT, fontStyle = FontStyle.BOLD))
    .feed(4.feed())
    .build(paperWidth = 380)
```

## API Utama

### Kotlin DSL

Selain chained builder, library menyediakan type-safe Kotlin DSL melalui fungsi
`print`. DSL menghasilkan objek `Print` yang sama, jadi seluruh API `build()`
dan komponen lama tetap kompatibel.

```kotlin
val receipt = print {
    config(scale = 2f, defaultFont = font(R.font.inconsolata))
    orientation(PrintOrientation.VERTICAL)

    text("TOKO JAYA", align = Align.CENTER, fontStyle = FontStyle.BOLD)
    feed()

    absolute {
        text("TID: 123456")
        text("MID: 123456789012", align = Align.RIGHT)
    }

    flex {
        text("TOTAL", flex = 0.4f, fontSize = FontSize.LARGE)
        text("RP. 200.000", flex = 0.6f, align = Align.RIGHT)
    }

    keyValues(
        "BATCH" to "000123",
        "INVOICE" to "000456",
        useMonospace = true
    )

    singleLine()
    doubleLine(isDash = true)
    feed(24)
}

val bitmap = receipt.build(paperWidth = 380)
```

Elemen yang tersedia pada scope utama:

| DSL | Komponen/API |
| --- | --- |
| `item(component)` | Menambahkan `BasePrint` custom. |
| `text(...)` | `PrintText` atau `PrintTextFont` bila `typeface` diberikan. |
| `image(...)` | `PrintImage`. |
| `absolute { ... }` | `LayoutAbsolute`. |
| `flex { ... }` | `LayoutFlex`; setiap child menerima bobot `flex`. |
| `keyValues(...)` | `LayoutKeyValue`. |
| `feed(...)` | Jarak kosong. |
| `singleLine(...)` | Garis tunggal. |
| `doubleLine(...)` | Garis ganda. |
| `config(...)` | Konfigurasi skala/font. |
| `orientation(...)`, `horizontal()`, `vertical()` | Orientasi output. |

Untuk menggabungkan DSL dengan builder existing, gunakan extension `dsl`:

```kotlin
val receipt = Print()
    .add(PrintText("HEADER"))
    .dsl {
        text("Content")
        feed()
    }
    .add(PrintText("FOOTER"))
```

### `Print`

`Print` adalah builder utama untuk menyusun receipt.

```kotlin
val print = Print()
```

Method penting:

| Method | Fungsi |
| --- | --- |
| `config(scale, defaultFont, defaultTextSize)` | Mengatur skala render, font default, dan ukuran teks default. |
| `add(printItem)` | Menambahkan komponen receipt. |
| `feed()` | Menambahkan jarak kosong default. |
| `feed(size)` | Menambahkan jarak kosong dengan tinggi tertentu dalam pixel. |
| `singleLine(isDash)` | Menambahkan garis horizontal tunggal. |
| `doubleLineLine(isDash)` | Menambahkan garis horizontal ganda. |
| `orientation(orientation)` | Mengatur hasil menjadi `VERTICAL` atau `HORIZONTAL`. |
| `horizontal()` | Mengatur hasil horizontal dan merotasi seluruh content 90° searah jarum jam. |
| `vertical()` | Mengembalikan orientasi hasil ke mode vertikal. |
| `build()` | Membuat bitmap dengan lebar default `400`. |
| `build(paperWidth)` | Membuat bitmap dengan lebar custom. |
| `build(paperWidth, orientation)` | Membuat bitmap dengan orientasi tertentu. |
| `list()` | Mengembalikan daftar item yang sudah ditambahkan. |

Nilai default:

```kotlin
Print.FEED_SIZE = 12
Print.scale = 1f
Print.defaultFont = Typeface.MONOSPACE
Print.defaultTextSize = null
```

Catatan: `scale`, `defaultFont`, dan `defaultTextSize` disimpan di companion object, sehingga nilainya bersifat global untuk proses render berikutnya.

### Orientasi Horizontal

Secara default, `Print` menghasilkan bitmap vertikal. Untuk membuat hasil
horizontal, gunakan `horizontal()`:

```kotlin
val bitmap = Print()
    .horizontal()
    .add(PrintText("TOKO JAYA", align = Align.CENTER))
    .add(PrintText("Receipt horizontal"))
    .build(paperWidth = 380)
```

Atau berikan orientasi saat memanggil `build`:

```kotlin
val bitmap = Print()
    .add(PrintText("Receipt horizontal"))
    .build(380, PrintOrientation.HORIZONTAL)
```

Library tetap menghitung layout berdasarkan `paperWidth`, kemudian merotasi
seluruh content 90 derajat searah jarum jam. Karena itu, dimensi hasil horizontal
akan bertukar: `width = tinggi receipt vertikal` dan
`height = paperWidth * scale`. API lama tetap menghasilkan bitmap vertikal.

## Komponen Receipt

Semua komponen receipt mewarisi `BasePrint`.

```kotlin
abstract class BasePrint(val align: Align = Align.LEFT)
```

Setiap komponen memiliki tiga tahap:

| Tahap | Fungsi |
| --- | --- |
| `bound(vector)` | Menghitung batas atau layout berdasarkan lebar area render. |
| `height()` | Mengembalikan tinggi komponen. |
| `draw(canvas, vector)` | Menggambar komponen ke canvas. |

### Alignment

```kotlin
enum class Align {
    LEFT, CENTER, RIGHT
}
```

Alignment dipakai oleh teks dan gambar untuk menentukan posisi horizontal.

## Teks

### `PrintText`

Dipakai untuk mencetak teks dengan font default.

```kotlin
PrintText(
    text = "NO SIGNATURE REQUESTED",
    fontSize = FontSize.NORMAL,
    align = Align.CENTER,
    fontStyle = FontStyle.NORMAL
)
```

Ukuran teks:

```kotlin
enum class FontSize(val size: Int) {
    SMALL(16),
    NORMAL(20),
    LARGE(30)
}
```

Style teks:

```kotlin
enum class FontStyle {
    BOLD, ITALIC, NORMAL
}
```

Contoh:

```kotlin
.add(PrintText("SETTLED", fontStyle = FontStyle.BOLD))
.add(PrintText("Powered by Cashlez", align = Align.CENTER))
.add(PrintText("RP. 200.000", FontSize.LARGE, align = Align.RIGHT, fontStyle = FontStyle.BOLD))
```

`PrintText` menggunakan `StaticLayout`, sehingga teks panjang dapat wrap otomatis sesuai lebar area render.

### `PrintTextFont`

Dipakai jika satu teks perlu menggunakan font khusus yang berbeda dari font default.

```kotlin
val customTypeface = font(R.font.mynerve_regular)

PrintTextFont(
    typeface = customTypeface,
    text = "TOTAL",
    fontSize = FontSize.LARGE,
    align = Align.LEFT,
    fontStyle = FontStyle.BOLD
)
```

## Gambar

### `PrintImage`

Dipakai untuk mencetak gambar dari `Bitmap` atau string Base64.

```kotlin
PrintImage(logoBitmap, Align.CENTER)
```

Dengan width custom:

```kotlin
PrintImage(logoBitmap, align = Align.CENTER, width = 180)
```

Gambar akan diskalakan berdasarkan `width * Print.scale`.

Untuk logo printer thermal, biasanya gambar perlu dibuat hitam-putih:

```kotlin
val logo = (resources.getDrawable(R.drawable.logo_cashlez, theme) as BitmapDrawable)
    .bitmap
    .replaceColor()
```

## Layout

### `LayoutAbsolute`

`LayoutAbsolute` menggambar beberapa child pada baris yang sama dengan area lebar penuh. Ini umum dipakai untuk teks kiri dan kanan dalam satu baris.

```kotlin
LayoutAbsolute(
    children = arrayListOf(
        PrintText("TID: 123456"),
        PrintText("MID: 123456789012", align = Align.RIGHT)
    )
)
```

Tinggi layout diambil dari child paling tinggi.

### `LayoutFlex`

`LayoutFlex` membagi area horizontal berdasarkan bobot `flexes`.

```kotlin
LayoutFlex(
    children = arrayListOf(
        PrintText("REF NO  : 123456789012"),
        PrintText("MAPPR: 123456", align = Align.RIGHT)
    ),
    flexes = floatArrayOf(0.6f, 0.4f)
)
```

Aturan:

- Jumlah `children` harus sama dengan jumlah `flexes`.
- Nilai flex harus `>= 0`.
- Jika total flex bukan `1`, library akan menormalkan bobot otomatis.
- Jika total flex `0`, semua child diberi lebar sama.

### `LayoutKeyValue`

`LayoutKeyValue` dipakai untuk membuat daftar pasangan label dan value dengan kolom titik dua yang sejajar.

```kotlin
LayoutKeyValue(
    rows = listOf(
        "TID" to "12345678",
        "MID" to "123456789012",
        "REF.NO" to "12345678901267"
    ),
    textSizePx = 22f,
    useMonospace = true
)
```

Komponen ini berguna untuk receipt yang banyak memakai format:

```text
TID    : 12345678
MID    : 123456789012
REF.NO : 12345678901267
```

## Garis dan Spasi

### Feed

`feed()` menambahkan jarak kosong.

```kotlin
.feed()
.feed(24)
.feed(3.feed())
```

Extension `Int.feed()` mengalikan angka dengan `Print.FEED_SIZE`.

```kotlin
3.feed() // 3 * 12
```

### Single Line

```kotlin
.singleLine()
.singleLine(isDash = true)
```

### Double Line

```kotlin
.doubleLineLine()
.doubleLineLine(isDash = true)
```

## Extension Utility

### Bitmap

| Extension | Fungsi |
| --- | --- |
| `scaledBitmap(desiredWidth)` | Resize bitmap berdasarkan lebar target. |
| `blackBitmap()` | Mengubah bitmap menjadi grayscale. |
| `replaceColor()` | Mengubah semua pixel non-transparan menjadi hitam. |
| `replaceColorTransparent()` | Mengubah pixel putih menjadi transparan. |

### Font

```kotlin
val typeface = font(R.font.inconsolata)
```

`Context.font(@FontRes resId)` mengambil `Typeface` dari resource font dengan fallback untuk API lama.

## Contoh Receipt Lengkap

```kotlin
private fun buildReceipt(logo: Bitmap): Bitmap {
    return Print()
        .config(scale = 2f, defaultFont = font(R.font.inconsolata))
        .add(PrintImage(logo.replaceColor(), Align.CENTER))
        .feed()
        .add(
            PrintText(
                "Toko Jaya\nCentral Park\nJl Gatot Subroto Kav 12\nJakarta Barat",
                align = Align.CENTER
            )
        )
        .feed()
        .add(
            LayoutAbsolute(
                children = arrayListOf(
                    PrintText("TID: 123456"),
                    PrintText("MID: 123456789012", align = Align.RIGHT)
                )
            )
        )
        .add(PrintText("CARD TYPE: OFF-US GPN (DIP)"))
        .add(PrintText("1234********9456", fontStyle = FontStyle.BOLD))
        .add(PrintText("Jumadi Janjaya", fontStyle = FontStyle.BOLD))
        .add(PrintText("SETTLED", fontStyle = FontStyle.BOLD))
        .feed()
        .add(
            LayoutFlex(
                children = arrayListOf(
                    PrintText("REF NO  : 123456789012"),
                    PrintText("MAPPR: 123456", align = Align.RIGHT)
                ),
                flexes = floatArrayOf(0.6f, 0.4f)
            )
        )
        .add(
            LayoutAbsolute(
                children = arrayListOf(
                    PrintText("BATCH   : 123456789012"),
                    PrintText("INVOICE: 123456", align = Align.RIGHT)
                )
            )
        )
        .add(
            LayoutFlex(
                children = arrayListOf(
                    PrintText("DATETIME:"),
                    PrintText("22 FEBRUARI 2023/01:15:18 (GMT+07:00)", align = Align.RIGHT)
                ),
                flexes = floatArrayOf(0.3f, 0.7f)
            )
        )
        .feed(3.feed())
        .add(
            LayoutAbsolute(
                children = arrayListOf(
                    PrintText("TOTAL  :", FontSize.LARGE, fontStyle = FontStyle.BOLD),
                    PrintText("RP. 200.000", FontSize.LARGE, align = Align.RIGHT, fontStyle = FontStyle.BOLD)
                )
            )
        )
        .add(PrintText("TC:  123456789123"))
        .feed(2.feed())
        .add(PrintText("NO SIGNATURE REQUESTED", align = Align.CENTER))
        .add(PrintText("*** PIN VERIFICATION SUCCESS ***", align = Align.CENTER))
        .feed()
        .doubleLineLine(isDash = true)
        .add(
            PrintText(
                "I agree to pay the total amount above and I have received the goods and/or services accordingly",
                FontSize.SMALL.size,
                align = Align.CENTER
            )
        )
        .singleLine()
        .feed(3.feed())
        .add(PrintText("Powered by Cashlez", align = Align.CENTER))
        .feed(4.feed())
        .build(paperWidth = 380)
}
```

## Integrasi Dengan Printer

PrintBitmap hanya membuat bitmap. Pengiriman bitmap ke printer dilakukan oleh aplikasi melalui SDK printer masing-masing.

Contoh pola integrasi:

```kotlin
val receiptBitmap = buildReceipt(logo)

// Pseudocode, sesuaikan dengan SDK printer yang dipakai.
printer.printBitmap(receiptBitmap)
printer.feedLine(3)
printer.cutPaper()
```

Rekomendasi:

- Gunakan `paperWidth` sesuai lebar printable area printer.
- Untuk printer 58 mm, coba mulai dari `paperWidth = 380` sampai `400`.
- Untuk printer 80 mm, gunakan width lebih besar sesuai SDK dan density printer.
- Gunakan font monospace untuk receipt dengan kolom angka.
- Pastikan logo sudah hitam-putih agar hasil thermal lebih jelas.

## Catatan Ukuran dan Skala

`paperWidth` menentukan lebar bitmap akhir:

```kotlin
build(paperWidth = 380)
```

`scale` mengalikan ukuran render internal:

```kotlin
Print().config(scale = 2f)
```

Jika `paperWidth = 380` dan `scale = 2f`, bitmap akan dibuat dengan lebar `760 px`. Ini berguna untuk meningkatkan ketajaman hasil render, tetapi aplikasi harus memastikan SDK printer dapat menerima ukuran bitmap tersebut.

## Praktik Terbaik

- Gunakan `LayoutFlex` untuk baris yang perlu pembagian kolom eksplisit.
- Gunakan `LayoutAbsolute` untuk pola sederhana kiri-kanan dalam satu baris.
- Gunakan `LayoutKeyValue` untuk banyak pasangan label-value yang harus sejajar.
- Hindari teks terlalu panjang dalam kolom sempit, terutama untuk value kanan.
- Render preview ke `ImageView` saat development untuk memeriksa alignment.
- Pakai `replaceColor()` pada logo agar semua pixel non-transparan menjadi hitam.
- Simpan format header dan footer sebagai extension function agar reusable.

Contoh extension reusable:

```kotlin
private fun Print.addHeader(logo: Bitmap): Print {
    add(PrintImage(logo, Align.CENTER))
    feed()
    add(PrintText("Toko Jaya\nJakarta Barat", align = Align.CENTER))
    feed()
    return this
}
```

## Batasan

- Library belum mengirim data langsung ke printer.
- Library belum menyediakan ESC/POS command.
- `Print.config()` mengubah konfigurasi global di companion object.
- `PrintImage.height()` melakukan decode atau scaling saat penghitungan tinggi, sehingga sebaiknya gunakan bitmap yang sudah siap pakai untuk receipt besar.
- API `StaticLayout` yang dipakai masih bentuk constructor lama; jika target SDK dinaikkan, pertimbangkan migrasi ke `StaticLayout.Builder`.

## Build dan Verifikasi

Build library:

```bash
./gradlew :PrintBitmap:assemble
```

Build sample app:

```bash
./gradlew :app:assembleDebug
```

Menjalankan unit test:

```bash
./gradlew test
```

## Struktur Module

```text
PrintBitmap/src/main/java/com/lib/print/
├── Print.kt
├── PrintDsl.kt
├── PrinterExtension.kt
└── component/
    ├── BasePrint.kt
    ├── LayoutAbsolute.kt
    ├── LayoutFlex.kt
    ├── LayoutKeyValue.kt
    ├── PrintImage.kt
    ├── PrintText.kt
    └── PrintTextFont.kt
```

## Ringkasan Komponen

| Komponen | Kegunaan |
| --- | --- |
| `Print` | Builder utama receipt dan penghasil bitmap. |
| `PrintText` | Teks biasa dengan font default. |
| `PrintTextFont` | Teks dengan typeface custom. |
| `PrintImage` | Logo atau gambar dari Bitmap/Base64. |
| `LayoutAbsolute` | Beberapa item dalam satu baris area penuh. |
| `LayoutFlex` | Layout horizontal berbasis bobot. |
| `LayoutKeyValue` | Format label dan value sejajar. |
| `Feed` | Jarak kosong vertikal. |
| `SingleLine` | Garis horizontal tunggal. |
| `DoubleLine` | Garis horizontal ganda. |
