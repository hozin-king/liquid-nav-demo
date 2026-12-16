# Spesifikasi Liquid Navigation — ColorOS 17 / OneUI 9 / iOS 27

Sumber: video 720×720, 60 fps, 14,63 detik. Semua koordinat di bawah memakai kanvas video 720×720; persen adalah terhadap lebar/tinggi kanvas. Titik/lingkaran abu-abu kecil yang berpindah-pindah adalah indikator sentuh rekaman, **bukan** bagian UI.

## 1. Komposisi umum

- Latar hampir putih `#F7F7F8`, tanpa gradasi mencolok.
- Tiga pita sama tinggi, masing-masing ±240 px:
  - ColorOS: y 0–240.
  - OneUI: y 240–480.
  - iOS: y 480–720.
- Judul rata tengah di x=360, huruf sans tebal ±34 px, hitam `#111111`:
  - `ColorOS 17`, baseline sekitar y=48.
  - `OneUI 9`, baseline sekitar y=288.
  - `iOS 27`, baseline sekitar y=528.
- Semua bar berbentuk kapsul penuh: radius = setengah tinggi bar.
- Bar kaca putih sangat terang, opacity ±0,88–0,96, garis tepi abu-abu sangat tipis, bayangan lembut ke bawah ±12–20 px blur, offset y ±6–10 px, hitam opacity ±0,08.
- Ikon selalu di atas label. Ikon ±34–40 px; label ±19–21 px. Jarak pusat ikon ke baseline label ±38–44 px.
- Tiga item dibagi rata. Area sentuh tiap item selebar slotnya dan setinggi bar, bukan hanya ikon/label.

## 2. ColorOS 17

### Geometri

- Bar utama: x=36–505, y=72–166; ukuran ±469×94 px (65,1% × 13,1% kanvas), radius 47 px.
- Pusat item:
  - `Calls`: x≈128.
  - `Contacts`: x≈272.
  - `Data services`: x≈414.
- Pusat ikon y≈104; baseline label y≈145.
- Ikon:
  - Calls: gagang telepon miring.
  - Contacts: dua siluet orang tumpang tindih.
  - Data services: etalase/toko dengan atap bergelombang.
- Tombol samping kanan terpisah dari bar:
  - Lingkaran pusat (628,119), diameter ±112 px; x=572–684, y=63–175.
  - Celah dari bar utama ±67 px.
  - Oranye gradasi halus `#FF8A4C` di kiri/atas ke `#FF6535` di kanan/bawah.
  - Ikon keypad putih: 3 kolom × 3 baris titik, ditambah 1 titik tengah di baris keempat; titik ±7 px, jarak pusat ±17 px.
  - Bayangan oranye/abu-abu lembut di bawah.

### Keadaan dan gerak

- **Tidak ada pill latar aktif** seperti OneUI/iOS.
- Item aktif dibedakan oleh ikon terisi hitam pekat; item tidak aktif berupa outline abu-abu gelap `#4A4A4A`. Label aktif sedikit lebih tebal/gelap.
- Ketuk item: ikon lama kembali outline dan ikon baru terisi hitam; perubahan terasa cepat ±120–200 ms, dengan skala ikon aktif ±1,05–1,10 lalu kembali 1,00.
- Geser horizontal di dalam bar: keadaan aktif berpindah saat jari melewati batas tengah slot. Tidak ada lensa besar yang mengikuti jari; umpan balik terutama pergantian fill ikon dan sedikit pembesaran ikon yang disentuh.
- Tombol oranye saat ditekan/ditarik berubah bentuk seperti bahan lunak:
  - Lebar menyusut sampai ±0,80–0,86 diameter awal.
  - Tinggi memanjang sampai ±1,08–1,14 diameter awal, membentuk oval vertikal.
  - Titik keypad ikut terkompresi horizontal, tetap putih dan terbaca.
  - Saat dilepas, kembali bulat dengan pegas ±300–450 ms dan sedikit overshoot; tidak berpindah posisi permanen.

## 3. OneUI 9

### Geometri

- Bar: x=116–604, y=336–428; ukuran ±488×92 px (67,8% × 12,8% kanvas), radius 46 px. Bar ini rata tengah dan **tanpa tombol samping**.
- Pusat item:
  - `Keypad`: x≈198.
  - `Recents`: x≈360.
  - `Contacts`: x≈522.
- Pusat ikon y≈368; baseline label y≈408.
- Ikon outline hitam/abu-abu gelap:
  - Keypad: titik 3 kolom, baris terakhir satu titik tengah.
  - Recents: gagang telepon dengan panah keluar ke kanan atas.
  - Contacts: siluet satu orang.
- Pill aktif awal pada Keypad:
  - x=122–278, y=341–423; ukuran ±156×82 px, radius 41 px.
  - Warna abu-abu muda `#DEDEDE`–`#E3E3E3`, tanpa garis tepi keras.
  - Inset ±5–6 px dari tepi bar.

### Keadaan dan gerak

- Warna ikon/label tidak berubah menjadi warna aksen. Item aktif hanya ditandai pill abu-abu dan label lebih tebal.
- Ketuk item lain: pill meluncur horizontal ke slot tujuan dalam ±300–420 ms. Selama bergerak pill memanjang menjadi ±1,12–1,30 lebar slot, lalu menyusut ke lebar normal saat tiba.
- Tekan-tahan lalu geser: pusat pill mengikuti jari dengan sedikit kelambatan pegas. Pill tetap di dalam tinggi bar; tidak membesar keluar seperti lensa iOS.
- Magnifikasi sangat ringan: ikon dan label terdekat membesar ±1,05–1,12 dan label menjadi tebal ketika pusat pill melewatinya. Tidak ada refraksi/chromatic aberration yang jelas.
- Lepas jari: pill snap ke slot terdekat, overshoot kecil ±2–5 px, lalu diam. Total settle ±250–400 ms.

## 4. iOS 27

### Geometri

- Bar utama: x=32–568, y=576–668; ukuran ±536×92 px (74,4% × 12,8% kanvas), radius 46 px.
- Pusat item:
  - `Llamadas`: x≈128.
  - `Contactos`: x≈278.
  - `Teclado`: x≈452.
- Pusat ikon y≈608; baseline label y≈649.
- Ikon tidak aktif terisi hitam:
  - Llamadas: lingkaran hitam dengan jarum/jam putih.
  - Contactos: lingkaran hitam dengan siluet orang putih.
  - Teclado: keypad titik 3×3.
- Badge Llamadas: lingkaran merah `#FF3B30`, diameter ±28 px, pusat sekitar (168,596), teks putih `1` ±17 px. Badge menimpa kanan atas ikon.
- Pill aktif awal pada Teclado:
  - x=348–562, y=582–662; ukuran ±214×80 px, radius 40 px.
  - Abu-abu sangat muda `#E1E4E8`, inset ±6 px dari bar.
  - Ikon dan label aktif biru iOS `#007AFF`.
- Tombol pencarian terpisah:
  - Lingkaran pusat (632,622), diameter ±92 px; x=586–678, y=576–668.
  - Celah dari bar ±18 px.
  - Kaca putih, garis tepi abu-abu tipis, ikon kaca pembesar hitam ±38 px.
  - Saat ditekan/ditarik, tombol dapat membesar menjadi ±1,15–1,30 diameter dan ikon memudar; saat lepas menyusut kembali dengan pegas.

### Keadaan diam

- Item aktif: pill abu-abu + ikon dan label biru.
- Item tidak aktif: ikon hitam, label hitam/abu-abu sangat gelap.
- Badge merah tetap terlihat dan tidak berubah warna oleh keadaan aktif.

### Tekan, geser, dan liquid glass

Ini bagian paling khas dan harus dibedakan dari sekadar pill geser biasa.

1. **Mulai tekan pada item/pill**
   - Pill berubah menjadi lensa kaca transparan, bukan abu-abu pekat.
   - Lensa membesar keluar dari bar: tinggi ±1,25–1,45 tinggi bar (sekitar 115–133 px), lebar ±1,20–1,65 lebar slot.
   - Tepi lensa terang, hampir putih, dengan highlight atas dan bayangan lembut; bagian tengah sangat transparan.
   - Ikon dan label di bawah lensa terlihat diperbesar ±1,5–2,0 kali dan terdistorsi mengikuti kelengkungan lensa.
   - Ada pemisahan warna/refraksi biru-cyan di tepi, terutama pada ikon yang sedang dilewati. Item terdekat berubah biru sebelum jari dilepas.

2. **Geser horizontal**
   - Pusat lensa mengikuti jari secara kontinu, bukan melompat antar-slot.
   - Ada kelambatan pegas kecil: lensa tertinggal beberapa piksel saat arah berubah, lalu menyusul.
   - Saat bergerak cepat, lensa memanjang horizontal dan sedikit menipis vertikal; saat melambat, kembali lebih bulat/tebal.
   - Ikon yang masuk ke lensa membesar dan berubah biru; ikon yang keluar mengecil kembali dan kembali hitam. Label ikut membesar, terpotong/terdistorsi oleh tepi lensa, dan berubah biru pada item terdekat.
   - Badge merah ikut terlihat melalui lensa dan dapat tampak membesar, tetapi tetap merah dengan angka putih.

3. **Lepas jari**
   - Lensa snap ke item terdekat dari pusat jari/lensa.
   - Ukuran menyusut dari lensa besar menjadi pill aktif normal di dalam bar.
   - Gerak pegas ±350–550 ms: sedikit overshoot melewati pusat slot, pantulan balik kecil, lalu diam.
   - Warna biru dipertahankan hanya pada item tujuan; pill kembali abu-abu muda `#E1E4E8`.

4. **Ketuk langsung**
   - Lensa/pill tetap menganimasikan perjalanan ke item tujuan, membesar sesaat di tengah perjalanan, lalu menyusut menjadi pill aktif. Jangan mengganti keadaan secara instan.

## 5. Parameter implementasi yang disarankan

- Model posisi indikator memakai koordinat kontinu `x`, bukan indeks diskret, selama jari menempel.
- Target snap adalah pusat slot terdekat; gunakan spring underdamped:
  - ColorOS ikon: respons cepat, damping tinggi, hampir tanpa overshoot.
  - OneUI pill: stiffness sedang, damping ±0,82–0,90.
  - iOS lensa: stiffness sedang-rendah, damping ±0,68–0,80 agar overshoot terlihat.
- Skala lensa iOS dihitung dari kecepatan dan status tekan:
  - Diam: lebar 1,00 slot, tinggi 0,87 bar.
  - Ditekan: lebar 1,25–1,45 slot, tinggi 1,25–1,40 bar.
  - Geser cepat: lebar sampai 1,65 slot, tinggi turun ke ±1,15 bar.
- Magnifikasi konten iOS harus berupa transform/refraksi lokal di dalam lensa. Sekadar memperbesar seluruh item di luar lensa tidak sama dengan video.
- Semua animasi harus dapat diinterupsi: menyentuh lagi di tengah pegas mengambil alih posisi dan kecepatan saat itu, bukan mengulang dari awal.
- Haptic ringan saat melewati batas slot dan saat snap cocok dengan perilaku yang terlihat, tetapi tidak dapat dibuktikan dari video.
