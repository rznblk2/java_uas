# DESIGN.md: Sistem Desain LioLio.id (Toko Game & Konsol)

## Design Read
Reading this as: aplikasi e-commerce toko fisik dan sistem informasi operasional (POS, gudang, retur media, penggajian, dan biaya operasional) untuk pelanggan serta staf Toko Game LioLio.id, dalam bahasa visual retail gaming yang taktil dan terang dengan opsi mode gelap kontras tinggi, dial `ENERGY 2 / RHYTHM 2 / MOTION 1`.

## Catatan Keputusan Arah Desain (R-37)
Pemilik proyek menyetujui penerapan aturan `antislop` penuh di atas identitas visual referensi Figma LioLio.id: menghapus karakter em dash (R-02), menghapus pill badge dekoratif dan ikon sparkle di atas judul utama H1 (R-09, R-04), menghitung angka unit terjual murni dari transaksi database tanpa angka statis buatan (R-17), serta menghilangkan seluruh fitur maupun produk pre-order.

## Dials Liveliness
- `ENERGY 2`: kontras tipografi tegas antara judul halaman, harga produk, dan kartu permukaan bertinta lembut sesuai identitas LioLio.id.
- `RHYTHM 2`: komposisi bervariasi berdasarkan fungsi layar (split hero + 4 kartu kategori taktil di Beranda, grid filterable di Katalog, panel dua kolom aktif di Kasir POS, serta kartu metrik berwarna fungsional dan tabel keputusan di Portal Staf).
- `MOTION 1`: hanya perubahan state hover, focus-visible, dan buka/tutup dialog instan yang menghormati `prefers-reduced-motion: reduce`, tanpa animasi berulang.

## Motif Identitas
Pasangan warna Royal Indigo (`#4F46E5`) dan Rose Action (`#BE123C`) dari logotype `LioLio.id` yang membedakan aksi transaksi utama (beli/simpan/cetak) dari aksi stok masuk & restock gudang, dipadukan dengan ilustrasi SVG perangkat keras konsol/kaset spesifik platform pada kartu produk.

## Alasan Satu Baris Setiap Keputusan Visual (R-31)
- **Palet warna (2 warna inti netral + 1 primer + 1 aksen operasional, R-29):** Indigo `#4F46E5` menandai aksi transaksi utama dan navigasi aktif, sedangkan Rose `#BE123C` khusus menandai aksi restock stok menipis agar staf gudang mengenali prioritas stok dalam sekali lihat.
- **Tipografi (`Plus Jakarta Sans` dengan fallback sistem UI, dan `JetBrains Mono` khusus kode nota/ID, R-06):** Sans geometris humanis menjaga keterbacaan tabel harga Rupiah pada ukuran kecil, sementara font monospace dipakai khusus pada nomor faktur/ID (`PRD-001`, `NTA-202612-004`, `RTR-202612-001`) agar pemindaian kode presisi.
- **Tata letak per layar (R-05, C-3):** Setiap halaman disusun berdasarkan satu keputusan utama pengguna (Beranda untuk memilih kategori konsol, POS untuk merakit nota dalam satu layar tanpa scroll bolak-balik, Laporan untuk memfilter & mengunduh data nyata).
- **Skala jarak / spacing:** Skala 4px/8px (`8, 12, 16, 24, 32, 48px`) memisahkan grup kontrol formulir dari tabel data dan menyusut proporsional pada layar ponsel tanpa menyisakan ruang kosong berlebih.
- **Penggunaan kartu & variasi hierarki (R-14):** Kartu berlatar warna lembut hanya digunakan untuk empat kategori perangkat utama dan empat indikator ringkasan operasional, sedangkan daftar transaksi menggunakan tabel terstruktur agar perbandingan angka sejajar.
- **Skala radius sudut (R-11):** Tiga tingkat radius membedakan fungsi komponen: `18px` untuk kontainer kartu/modal, `10px` untuk tombol dan input formulir, serta `999px` khusus chip status nyata (`Aman`, `Menipis`, `Habis`, `Diproses`, `Selesai`).
- **Bayangan / elevasi (R-12):** Bayangan lembut hanya diterapkan pada dialog modal dan panel nota kasir mengambang (`elevation`), sementara kartu daftar di halaman duduk rata dengan garis batas kontras `>= 3:1`.
- **Ikon & ilustrasi produk (R-04, R-22):** Ikon SVG dibuat relevan langsung dengan perangkat fisik (konsol vertikal PS5, handheld Switch/Vita, cakram game, memory card, dan gamepad) serta ikon navigasi selalu berpasangan dengan label teks.
- **Tema Terang & Gelap (R-21, R-34):** Mode terang menjadi bawaan ritel LioLio.id dan dilengkapi tombol pengalih mode gelap fungsional di bilah navigasi agar kasir atau staf yang bekerja pada pencahayaan toko redup tetap nyaman membaca layar.

## Tabel Verifikasi Kontras WCAG AA (`contrast-check.py`, R-25)

### Mode Terang
| Elemen | Foreground | Background | Rasio | Status AA |
|---|---|---|---|---|
| Teks utama pada latar halaman | `#0F172A` | `#F8FAFC` | `17.06:1` | PASS |
| Teks utama pada kartu putih | `#0F172A` | `#FFFFFF` | `17.85:1` | PASS |
| Teks sekunder / label | `#475569` | `#FFFFFF` | `7.58:1` | PASS |
| Tombol utama Indigo | `#FFFFFF` | `#4F46E5` | `6.29:1` | PASS |
| Tombol Restock Rose | `#FFFFFF` | `#BE123C` | `6.29:1` | PASS |
| Chip Indigo aktif | `#3730A3` | `#EEF2FF` | `8.88:1` | PASS |
| Chip Status Aman / Selesai | `#065F46` | `#D1FAE5` | `6.78:1` | PASS |
| Chip Status Diproses / Peringatan | `#92400E` | `#FEF3C7` | `6.37:1` | PASS |
| Chip Status Menipis / Habis | `#9F1239` | `#FFE4E6` | `6.68:1` | PASS |
| Chip Info / Retur | `#075985` | `#E0F2FE` | `6.59:1` | PASS |
| Garis batas kontrol input/tombol | `#64748B` | `#FFFFFF` | `4.76:1` | PASS (`>= 3:1`) |

### Mode Gelap
| Elemen | Foreground | Background | Rasio | Status AA |
|---|---|---|---|---|
| Teks utama pada latar halaman | `#F8FAFC` | `#0B1120` | `18.00:1` | PASS |
| Teks utama pada kartu gelap | `#F8FAFC` | `#111827` | `16.96:1` | PASS |
| Teks sekunder / label | `#CBD5E1` | `#111827` | `11.95:1` | PASS |
| Tombol utama Indigo | `#FFFFFF` | `#4F46E5` | `6.29:1` | PASS |
| Chip Indigo aktif | `#C7D2FE` | `#1E1B4B` | `10.72:1` | PASS |
| Chip Status Aman / Selesai | `#A7F3D0` | `#064E3B` | `7.58:1` | PASS |
| Chip Status Diproses / Peringatan | `#FDE68A` | `#451A03` | `12.03:1` | PASS |
| Chip Status Menipis / Habis | `#FECDD3` | `#4C0519` | `11.08:1` | PASS |
| Chip Info / Retur | `#BAE6FD` | `#082F49` | `10.46:1` | PASS |
| Garis batas kontrol & cincin fokus | `#64748B` / `#818CF8` | `#111827` | `3.73:1` / `5.95:1` | PASS (`>= 3:1`) |
