# Audit Visual Liquid Nav Demo — Checklist Perbaikan Glass 3D

Tanggal audit: 16 Desember 2026  
Sumber pembanding: video asli 720×720, 60 fps, 14,63 detik dan `SPEC.md`.  
Sumber hasil terbaru: tangkapan layar perangkat 921×2048 pukul 17:59:53 WIB.

## Kesimpulan

Keluhan “gak glass-glass 3D” terbukti dari tangkapan layar. Masalah utamanya bukan hanya kurang transparan, tetapi material bar dan indikator masih terbaca sebagai bidang abu-abu datar:

- Bar terlalu abu-abu dan pekat, bukan kaca putih terang.
- Indikator terlalu besar, terlalu tinggi, dan terlalu solid.
- ColorOS ikut diberi pill abu-abu, padahal video asli tidak memakai pill aktif.
- Tombol oranye ColorOS berubah menjadi krem pucat, sehingga titik putih hampir hilang.
- Ikon, label, dan judul terlalu besar; label aktif menyentuh bahkan terpotong tepi bawah indikator.
- Highlight tepi, pantulan permukaan, bayangan kontak, dan kedalaman lensa belum terlihat.
- Latar polos tidak memberi kontras material yang cukup untuk membuktikan transparansi/refraksi.

Perbaikan harus mengubah material dan geometri bersama-sama. Menambah opacity saja tidak akan menghasilkan kesan glass 3D.

## Prioritas P0 — wajib agar terlihat seperti video

### 1. Warna latar dan panggung demo

- [ ] Pertahankan latar utama hampir putih `#F7F7F8` agar tetap setia pada video.
- [ ] Jangan membuat bar berwarna abu-abu `#E2E2E4`–`#E6E6E8` di atas latar tersebut; bar harus lebih terang dari latar, mendekati putih.
- [ ] Tambahkan ambient tint sangat halus di belakang tiap bar, misalnya radial biru/oranye/ungu dengan opacity 4–8%, hanya untuk memperlihatkan transparansi dan tepi kaca.
- [ ] Sediakan mode uji latar berwarna/bergradasi bila perlu untuk membuktikan blur dan refraksi, tetapi mode bawaan tetap latar terang seperti video.
- [ ] Kurangi ruang kosong vertikal atau pusatkan tiga kelompok secara optik; pada tangkapan layar kelompok terasa melayang di tengah layar tinggi.
- [ ] Pastikan status bar dan navigation bar tidak mengganggu kesan panggung demo; gunakan inset aman dan warna sistem yang menyatu dengan latar.

### 2. Transparansi dan material kaca bar

- [ ] Ubah isi bar menjadi putih translusen sekitar 72–88% opacity, bukan abu-abu solid.
- [ ] Gunakan gradasi vertikal halus: bagian atas lebih putih/terang, bagian tengah hampir transparan, bagian bawah sedikit lebih dingin/abu-biru.
- [ ] Tambahkan lapisan blur latar atau simulasi frosted glass di belakang isi bar; konten/latar di belakang harus tampak melunak, bukan tertutup warna pekat.
- [ ] Tambahkan lapisan tint kedua dengan opacity rendah untuk memberi ketebalan material.
- [ ] Hindari garis tepi abu-abu seragam yang keras. Tepi harus berupa rim light bergradasi: terang di atas/kiri, lebih redup di bawah/kanan.
- [ ] Bar ColorOS, OneUI, dan iOS boleh memakai basis material sama, tetapi indikatornya harus tetap berbeda sesuai karakter masing-masing sistem.

### 3. Highlight, pantulan, dan ketebalan tepi

- [ ] Tambahkan inner highlight 1–2 dp di tepi atas bar dengan putih 75–95% opacity.
- [ ] Tambahkan highlight sekunder yang lebih lembut di tepi bawah sebagai pantulan permukaan.
- [ ] Tambahkan specular streak diagonal/oval sangat tipis di permukaan atas bar, opacity sekitar 8–18%, tanpa terlihat seperti garis putih kasar.
- [ ] Buat tepi indikator memiliki highlight atas yang lebih kuat daripada bar agar indikator terasa berada di lapisan depan.
- [ ] Tambahkan inner shadow tipis di sisi bawah indikator untuk memberi ketebalan lensa.
- [ ] Saat indikator bergerak, highlight harus tetap masuk akal terhadap sumber cahaya, bukan ikut berputar atau berubah acak.
- [ ] Pada lensa iOS yang ditekan, tambahkan tepi refraksi biru-cyan sangat tipis dan pantulan putih di busur atas.

### 4. Shadow dan kedalaman

- [ ] Ganti bayangan tunggal yang datar dengan dua lapis:
  - bayangan kontak kecil, gelap lembut, dekat tepi bawah;
  - bayangan ambient lebih lebar, blur besar, opacity rendah.
- [ ] Acuan video: blur bayangan bar sekitar 12–20 px pada kanvas 720, offset vertikal 6–10 px, hitam sekitar 8% opacity.
- [ ] Indikator aktif harus memiliki bayangan sendiri yang lebih kecil dan lebih dekat daripada bayangan bar.
- [ ] Tombol oranye memakai bayangan ambient abu-abu plus glow/bayangan oranye sangat lembut.
- [ ] Tombol search iOS memakai bayangan kaca yang sama dengan bar, bukan lingkaran abu-abu datar.
- [ ] Jangan memakai elevation Android bawaan yang menghasilkan tepi bayangan keras atau abu-abu kotor.

### 5. Geometri bar, ikon, dan label

Perkiraan dari tangkapan layar 921 px dengan lebar logis sekitar 411 dp:

- Bar saat ini setinggi sekitar 76 dp; target visual dari video sekitar 52–56 dp.
- Ikon saat ini sekitar 34–38 dp; target sekitar 20–24 dp.
- Label saat ini sekitar 18–20 sp; target sekitar 11–13 sp.
- Judul saat ini sekitar 26 sp; target sekitar 19–22 sp.

Checklist:

- [ ] Kecilkan tinggi bar sampai rasio lebar:tinggi mendekati video:
  - ColorOS sekitar 5,0:1.
  - OneUI sekitar 5,3:1.
  - iOS sekitar 5,8:1.
- [ ] Kecilkan ikon menjadi sekitar 20–24 dp, dengan stroke lebih tipis dan konsisten.
- [ ] Kecilkan label menjadi sekitar 11–13 sp; label aktif boleh lebih tebal, bukan jauh lebih besar.
- [ ] Beri jarak ikon-label yang cukup; baseline label tidak boleh menyentuh tepi bawah indikator.
- [ ] Pusatkan pasangan ikon+label secara optik di dalam bar, bukan menempel ke bawah.
- [ ] Kecilkan judul `ColorOS 17`, `OneUI 9`, dan `iOS 27`; beri jarak judul-bar yang lebih rapat seperti video.
- [ ] Samakan lebar visual tiga kelompok secara proporsional; OneUI pada hasil terbaru terasa lebih pendek dan lebih gemuk daripada dua bar lain.
- [ ] Pertahankan area sentuh besar walaupun ikon/label visual dikecilkan.

## Prioritas P0 — indikator per sistem

### ColorOS 17

- [ ] Hapus pill abu-abu aktif sepenuhnya.
- [ ] Item aktif hanya dibedakan oleh ikon terisi hitam pekat dan label sedikit lebih tebal/gelap.
- [ ] Item tidak aktif memakai outline abu-abu gelap, bukan ikon hitam besar yang sama beratnya.
- [ ] Saat ditekan/digeser, gunakan pembesaran ikon ringan sekitar 1,05–1,10, bukan lensa besar.
- [ ] Pastikan `Calls`, `Contacts`, dan `Data services` tidak lagi terlihat seperti tombol abu-abu terpisah.

### OneUI 9

- [ ] Kecilkan pill aktif dan beri inset sekitar 3–4 dp dari tepi bar.
- [ ] Ubah warna pill menjadi abu-abu sangat muda sekitar `#DEDEDE`–`#E6E6E6`, bukan abu-abu sedang yang solid.
- [ ] Tambahkan highlight atas dan bayangan kontak sangat tipis pada pill.
- [ ] Label `Keypad` tidak boleh terpotong atau menempel ke bawah pill.
- [ ] Saat bergerak, pill memanjang sekitar 1,12–1,30 lebar slot lalu kembali normal.
- [ ] Magnifikasi ikon/label cukup 1,05–1,12; jangan membuat lensa iOS pada OneUI.

### iOS 27

- [ ] Saat diam, pill aktif tetap abu-abu sangat muda `#E1E4E8`, inset sekitar 3–4 dp, dengan ikon/label biru `#007AFF`.
- [ ] Kecilkan ikon keypad dan label `Teclado`; label tidak boleh keluar dari pill.
- [ ] Saat ditekan, pill harus berubah menjadi lensa transparan yang membesar keluar dari bar, bukan tetap oval abu-abu.
- [ ] Tinggi lensa saat ditekan sekitar 1,25–1,45 tinggi bar; lebar sekitar 1,20–1,65 lebar slot.
- [ ] Isi lensa jauh lebih transparan daripada pill diam; tepi lensa terang dan bagian tengah jernih.
- [ ] Ikon/label di bawah lensa dimagnifikasi sekitar 1,5–2,0 kali dengan distorsi lokal mengikuti kelengkungan.
- [ ] Item terdekat berubah biru sebelum jari dilepas; item yang keluar dari lensa kembali hitam.
- [ ] Tambahkan refraksi/chromatic edge biru-cyan tipis pada tepi lensa.
- [ ] Saat dilepas, lensa snap dengan overshoot kecil lalu menyusut menjadi pill aktif normal.

## Prioritas P0 — tombol samping

### Tombol oranye ColorOS

- [ ] Pulihkan warna oranye jenuh; hasil terbaru terlihat krem/beige pucat sehingga gagal menjadi aksen utama.
- [ ] Gunakan gradasi halus sekitar `#FF8A4C` di kiri/atas ke `#FF6535` di kanan/bawah.
- [ ] Titik keypad harus putih pekat dan kontras jelas.
- [ ] Tambahkan highlight atas kecil dan bayangan oranye lembut agar tombol terasa bulat/3D.
- [ ] Diameter tombol sekitar 1,15–1,22 tinggi bar ColorOS; jangan sebesar kapsul aktif saat ini secara visual.
- [ ] Saat ditekan/ditarik, tombol menyusut horizontal dan memanjang vertikal seperti bahan lunak, lalu spring kembali bulat.
- [ ] Titik keypad ikut terkompresi mengikuti deformasi tombol.

### Tombol search iOS

- [ ] Ubah lingkaran abu-abu datar menjadi kaca putih translusen seperti bar.
- [ ] Tambahkan rim light, highlight atas, dan bayangan lembut.
- [ ] Kecilkan ikon kaca pembesar agar proporsional terhadap lingkaran.
- [ ] Saat ditekan/ditarik, tombol membesar sekitar 1,15–1,30 kali dan ikon dapat memudar; saat lepas spring kembali.

## Prioritas P1 — detail ikon dan tipografi

- [ ] Ikon telepon ColorOS dibuat lebih ramping dan miring seperti video, bukan gagang telepon tebal besar.
- [ ] Ikon kontak ColorOS harus jelas dua siluet tumpang tindih dengan stroke ringan.
- [ ] Ikon Data services harus terbaca sebagai etalase/toko beratap gelombang, bukan rumah sederhana.
- [ ] Ikon Recents OneUI perlu panah keluar yang jelas tetapi tidak terlalu tebal.
- [ ] Ikon Llamadas dan Contactos iOS memakai lingkaran hitam terisi dengan simbol putih; ukuran lingkaran dikecilkan.
- [ ] Badge merah `1` dipertahankan, tetapi ukurannya disesuaikan setelah ikon dikecilkan dan tidak menutupi label.
- [ ] Gunakan bobot font label reguler/medium; hindari bold besar yang membuat bar terasa seperti tombol Android lama.
- [ ] Judul memakai sans tebal yang lebih ringkas, bukan huruf sangat besar dan renggang.

## Prioritas P1 — gerak yang mendukung kesan glass

- [ ] Indikator mengikuti jari secara kontinu, bukan melompat antar-slot.
- [ ] Kecepatan geser memengaruhi peregangan horizontal dan penipisan vertikal.
- [ ] Spring dapat diinterupsi di tengah jalan tanpa mengulang animasi dari awal.
- [ ] OneUI memakai damping lebih tinggi; iOS memakai damping lebih rendah agar overshoot lensa terlihat.
- [ ] Highlight dan bayangan indikator berubah halus mengikuti skala/kecepatan.
- [ ] Magnifikasi hanya terjadi di dalam lensa iOS; jangan memperbesar seluruh item di luar lensa.
- [ ] Tambahkan haptic ringan saat melewati batas slot dan saat snap, bila perangkat mendukung.

## Kriteria penerimaan visual

- [ ] Pada keadaan diam, bar terlihat putih kaca terang, bukan abu-abu solid.
- [ ] Tepi atas bar dan indikator memiliki highlight yang terlihat pada tangkapan layar.
- [ ] Bayangan terasa lembut dan berlapis, bukan outline abu-abu.
- [ ] ColorOS tidak memiliki pill aktif.
- [ ] Tombol ColorOS benar-benar oranye jenuh dengan titik putih kontras.
- [ ] OneUI memiliki pill abu-abu muda kecil dengan inset jelas.
- [ ] iOS diam memiliki pill muda dan teks biru; iOS ditekan berubah menjadi lensa transparan besar.
- [ ] Tidak ada label yang terpotong, menempel ke tepi bawah, atau keluar dari indikator.
- [ ] Ikon dan label terlihat ringan seperti video, bukan memenuhi hampir seluruh tinggi bar.
- [ ] Saat digeser cepat, indikator/lensa meregang dan menyusut vertikal secara meyakinkan.
- [ ] Saat dilepas, indikator snap dengan pegas dan overshoot kecil, lalu diam tepat di slot tujuan.
- [ ] Hasil akhir dibandingkan berdampingan dengan frame video pada ukuran tampilan yang sama sebelum dinyatakan persis.
