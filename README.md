# PitStop Android Frontend

UI prototype aplikasi manajemen bengkel berdasarkan `PitStop Workshop App UI Storyboard.png`.

## Progres minggu ini

**Status:** Auth dan Customer CRUD terhubung API. Kendaraan memiliki list API reachable dari Pelanggan.

### Progress Awal — 24–27 November 2026

| Tanggal | Progress |
|---|---|
| 24 November | Fondasi Android, splash, login, register, dashboard, logo PitStop, customer, vehicle, sparepart, service, profile, dan wireframe utama |
| 25 November | Screen SRS tambahan: supplier, kategori, master data, operasional, laporan, notification, dan UI states |
| 27 November | Struktur layer Android dipisah; `ui/screens`, `ui/controller`, `ui/viewmodel`, `data/remote`, `data/local`, `data/model`, dan `data/repository` |

Commit awal penting:

```text
8a9b813 chore: initialize PitStop Android frontend
d4cba4e refactor: keep MainActivity as thin UI entry point
4541d29 feat: add splash login and shared wireframe components
84eea7d feat: add registration wireframe flow
218c24e feat: add dashboard KPI and recent service wireframe
b361848 feat: add transparent PitStop logo asset
d33951d feat: add supplier management wireframe
704b541 feat: add remaining SRS master and operational UI
5a0a70b refactor: organize Android layers by UI architecture
```

### Progress Minggu Sebelumnya — 30 November–2 Desember 2026

| Tanggal | Progress |
|---|---|
| 30 November | Login/register Android terhubung Auth API; validasi kosong diperbaiki; status HTTP ditampilkan; README auth diperbarui |
| 1 Desember | Struktur Android dipisah; `MainActivity` dibuat tipis; session login, token storage, restore session, dan logout ditambahkan |
| 2 Desember | Emulator memakai `adb reverse`; profil membaca akun login; badge notifikasi dummy dihapus; Back ditambahkan ke child screens; Customer API dan ViewModel dibuat |

Commit penting:

```text
380c337 docs: update Android auth integration status
00edb27 fix: prevent empty Android login bypass
424b186 feat: connect Android auth screens to API
0f5f3d0 refactor: separate Android app feature and data layers
8d778a9 feat: persist Android auth tokens
f044a2e feat: restore and clear Android auth session
e552e63 fix: use emulator reverse API connection
309b54b fix: show logged-in user in Android profile
dd72247 fix: add back navigation to child screens
ea078ba feat: connect Android customer list to API
aaad7c2 feat: connect Android customer create form
0802ffb feat: complete Android customer CRUD UI
```

### Progress 3 Desember 2026

| Fitur | Progress |
|---|---|
| Customer | CRUD Android: list dari DB, search, tambah, edit, hapus |
| Customer form | Nama, alamat, email, nomor telepon, validasi, Back |
| Vehicle | Route dan list API dari Customer; form terpisah |
| Back navigation | Tombol `← Kembali` pada child screen/form |
| Bottom navigation | Ikon Beranda, Sparepart, Servis, Pelanggan, Profil |
| Verifikasi | `BUILD SUCCESSFUL`; APK ter-install di emulator |

Alur SRS kendaraan:

```text
Pelanggan → pilih customer → Kendaraan → Tambah Kendaraan
```

Customer form tidak memuat field kendaraan. Kendaraan memakai relasi `customer_id`.

### Progress 3 Desember 2026

| Fitur | Status |
|---|---|
| Customer | Full Android CRUD: list, search, tambah, edit, hapus |
| Vehicle | List API dan route dari Customer; form CRUD masih berikutnya |
| Bottom navigation | Ikon ditambahkan untuk Beranda, Sparepart, Servis, Pelanggan, Profil |
| Verifikasi | `assembleDebug` berhasil; runtime visual perlu cek emulator |

API memakai `adb reverse tcp:3000 tcp:3000` dan base `http://127.0.0.1:3000/api/v1`.

| Area | Status |
|---|---|
| Splash | Selesai: logo, tagline, indicator |
| Login | Selesai: field, remember me, forgot password, Google, register link |
| Register | Selesai: back action, 4 field, tombol daftar, login link |
| Dashboard | Selesai: header logo, KPI, ringkasan, alert stok, servis terbaru |
| Sparepart | Selesai: search, filter stok, list card, FAB |
| Kategori | Selesai: search dan list kategori |
| Pelanggan | Selesai: search, list card, jumlah kendaraan, FAB |
| Kendaraan | Selesai: detail, pemilik, spesifikasi, riwayat, edit |
| Servis | Selesai: form, riwayat, filter status, search, export action |
| Profil | Selesai: account card, role, menu, logout |
| Supplier | Selesai prototype: reachable route, search, supplier cards, FAB |
| Lupa Password | Selesai prototype: email reset form |
| Form Pelanggan | Selesai prototype: tambah pelanggan |
| Detail Servis | Selesai prototype: status, pelanggan, sparepart |
| Pengguna & Role | Selesai prototype: Admin/Mekanik list |
| Notifikasi | Selesai prototype: notification list |
| Form master | Selesai prototype: sparepart, kategori, supplier, kendaraan |
| Profil edit | Selesai prototype: ubah profil |
| Pergerakan stok | Selesai prototype: riwayat stok |
| Atribut servis | Selesai prototype: keluhan, diagnosa, tindakan, catatan |
| Laporan | Selesai prototype: ringkasan dan export |
| UI states | Selesai prototype: loading, empty, error, delete, export success |
| Navigation | Selesai prototype: bottom tabs dan feature routes |
| Backend/API/CRUD/DB | Backend aktif; Customer Android CRUD aktif; Vehicle Android masih parsial |

## Auth API

Login memakai . Backend harus berjalan di port 3000. Register API belum diverifikasi runtime.

## Struktur

- `app/src/main/java/com/example/pitstop/ui/screens/` — screen per fitur
- `app/src/main/java/com/example/pitstop/core/ui/components/` — logo dan komponen bersama
- `app/src/main/java/com/example/pitstop/app/navigation/` — route UI
- `app/src/main/java/com/example/pitstop/ui/theme/` — warna dan tema
- `app/src/main/res/drawable/pitstop_logo.png` — logo transparan

## Verifikasi

```bash
./gradlew :app:assembleDebug --no-daemon
```

Hasil terakhir: `BUILD SUCCESSFUL`.

## Catatan batasan

- Screen non-auth masih dummy/local.
- Callback tombol belum menyimpan data.
- Tidak ada API, database, autentikasi nyata, atau CRUD.
- Kemiripan visual perlu validasi screenshot emulator terhadap storyboard pada perangkat target.

## Commit UI terbaru

- `26affc5` connect wireframe add actions to feature routes
- `4362958` match splash screen branding to wireframe
- `9da7662` connect wireframe bottom navigation routes
- `c4981f3` register all wireframe feature routes
- `9c8cfe9` match empty error loading and export states to wireframe
- `b859753` add remaining SRS UI screens
- `704b541` add remaining SRS master and operational UI

## Pembaruan 4 Desember 2026 — Integrasi API penuh sesuai SRS v1.0

Bagian ini ditambahkan di atas riwayat di bawah; isi riwayat lama tidak diubah.

| Modul SRS | Status | Keterangan |
|---|---|---|
| 3.1 Autentikasi & sesi | Selesai | Login, registrasi (akun nonaktif), refresh token otomatis via OkHttp Authenticator, logout revoke, sesi di DataStore |
| 3.2 Manajemen pengguna | Selesai | Tab Pengguna: daftar, buat akun, aktivasi/nonaktivasi, ubah peran, hapus |
| 3.3 Kategori & sparepart | Selesai | CRUD kategori (Admin), inventaris sparepart + pencarian, filter stok menipis, badge Aman/Menipis/Habis |
| 3.4 Pelanggan & kendaraan | Selesai | CRUD pelanggan, kendaraan per pelanggan, `custom_specs` JSON key-value |
| 3.5 Riwayat servis | Selesai | Form servis (kendaraan, sparepart + qty, foto bukti), detail, hapus; stok dipotong server (409 bila kurang) |
| 3.6 Beranda & ekspor CSV | Selesai | Ringkasan KPI + peringatan stok + servis terbaru, ekspor CSV sparepart/servis lalu bagikan lewat Share Sheet |

Navigasi mengikuti SRS 4.1:

```text
Admin   : Beranda · Servis · Sparepart · Pelanggan · Pengguna
Mekanik : Sparepart · Kategori
```

Profil/keluar diakses dari tautan **Akun** pada header.

### Menjalankan (terbaru)

1. Jalankan backend (`../Backend`), database `pitstop` sudah di-seed.
2. Emulator memakai `http://10.0.2.2:3000/api/v1/` (default `BuildConfig.API_BASE_URL`).
3. Perangkat fisik / `adb reverse`:

```bash
adb reverse tcp:3000 tcp:3000
./gradlew :app:installDebug -PpitstopApiUrl=http://127.0.0.1:3000/api/v1/
```

Akun demo: `admin@pitstop.local / Admin12345` dan `mekanik@pitstop.local / Mekanik12345`.

### Struktur terbaru

```text
app/src/main/java/com/example/pitstop/
├── app/navigation/         # NavHost, route, bottom navigation per peran
├── core/ui/components/     # TopBar, BottomBar, KPI, badge stok, dialog, dropdown
├── core/ui/theme/          # Warna & tema PitStop
├── data/local/             # TokenStorage (DataStore)
├── data/model/             # DTO request/response API
├── data/remote/            # WebService (Retrofit) + ApiClient (interceptor & refresh)
├── data/repository/        # PitStopRepository + pemetaan error API
├── ui/viewmodel/           # Auth, Dashboard, Service, Sparepart, Category, Customer, Vehicle, User, Export
├── ui/screens/             # auth, dashboard, service, sparepart, customer, vehicle, users, export, profile
└── utils/                  # format Rupiah/tanggal, PhotoStore, CsvExport
```

`MainActivity` tetap tipis: hanya memasang `PitStopNavigation()`.

### Catatan teknis

- `minSdk 26`, `targetSdk 35` (SRS 2.4).
- Foto bukti servis disimpan di `filesDir/photos` via `FileProvider`; server hanya menerima nama berkas (`photo_path`).
- CSV UTF-8 disimpan di `cacheDir/exports` lalu dibagikan lewat `FileProvider` + Share Sheet.
- Layar supplier, stock movement, job attributes, dan notifikasi dummy dihapus karena tidak ada di SRS v1.0 (8 tabel).

### Acuan SRS terbaru (PitStop_SRS_0039-4)

Revisi SRS terakhir tetap memakai 22 REQ dan 8 tabel yang sama; yang bertambah adalah
Appendix D.9 (Relasi Antar Tabel) dan penegasan aturan `ON DELETE`. Hasil pemeriksaan
kesesuaian aplikasi ini ada di `../Backend/docs/srs-alignment.md` (22/22 REQ, 7/7 relasi).


---

### Pembaruan 5 Desember 2026 — daftar berpaginasi di semua layar

- Pelanggan, kendaraan, pengguna, dan sparepart memuat 20–50 baris pertama, lalu
  tombol **“Muat lebih banyak”** mengambil halaman berikutnya (`page`/`limit` API).
  Subjudul layar memakai `total` dari server, bukan jumlah baris yang sedang tampil.
- Detail kendaraan mengambil `GET /vehicles/:id`, tidak lagi mencari di daftar.
- Verifikasi di emulator: “1 pelanggan terdaftar”, “1 kendaraan · Budi Sumanto”,
  “3 akun · aktivasi & peran (RBAC)”, dan layar detail kendaraan menampilkan
  spesifikasi modifikasi (`color`, `engine_number`, `chassis_number`).
- Build: `assembleDebug` sukses (APK 14,8 MB), tanpa perubahan konfigurasi.


---

### Pembaruan 5 Desember 2026 (lanjutan) — layar Lupa Password berfungsi

- `ForgotPasswordScreen` sebelumnya prototipe mati (kolom teks tanpa state, tombol tanpa aksi).
  Sekarang: validasi format email (`Patterns.EMAIL_ADDRESS`), pesan galat jelas, lalu
  permintaan reset dikirim ke Admin lewat Share Sheet (WhatsApp/email) berisi email akun.
- SRS v1.0 tidak mengatur reset kata sandi mandiri, jadi layar ini **tidak** berpura-pura
  mengirim email reset; teksnya menjelaskan bahwa reset dilakukan Admin (menu Pengguna atau
  `npm run user:create`).
- Diverifikasi di emulator: layar terbuka dari tautan “Lupa kata sandi?”, email tidak valid
  memunculkan “Masukkan email yang valid, contoh: nama@pitstop.local”.


---

### Pembaruan 6 Desember 2026 — foto bukti bisa dilampirkan ulang

- **Penyebab foto "hilang"**: berkas foto disimpan di penyimpanan internal aplikasi
  (`files/photos`, sesuai REQ-SRV-04) sedangkan server hanya menyimpan nama berkasnya
  (`photo_path`). Begitu data aplikasi dibersihkan (`adb shell pm clear`), aplikasi dipasang
  ulang, atau pindah perangkat, berkasnya ikut terhapus sementara database tetap menunjuk
  nama berkas lama — jadi detail servis tampil tanpa gambar.
- **Perbaikan**: layar Detail Servis kini punya bagian Foto Bukti yang:
  - menampilkan pesan jelas bila berkas tidak ada lagi (bukan sekadar kosong),
  - menyediakan tombol **Lampirkan Foto / Ganti Foto** (galeri) dan **Lepas**,
  - mengunggah nama berkas baru lewat `PUT /services/{id}/photo`, jadi servis lama bisa
    dipulihkan tanpa mencatat ulang transaksi.
- Verifikasi di emulator: foto galeri dipilih → berkas masuk `files/photos` →
  `photo_path` di database ter-update → gambar tampil di detail servis.


---

### Pembaruan 6 Desember 2026 (lanjutan) — verifikasi setelah pembersihan database

Tidak ada perubahan kode. Setelah 12 tabel `legacy_*` diarsipkan dan dihapus dari skema
(lihat README Backend), aplikasi diuji ulang: Beranda menampilkan pelanggan 2, kendaraan 2,
servis bulan ini 1, pendapatan Rp 85.000, daftar servis terbaru tetap muncul, dan foto bukti
masih tampil. Tidak ada fungsi yang terdampak.


---

### Pembaruan 6 Desember 2026 (lanjutan) — desain Beranda & ikon

- **Beranda dirapikan mengikuti acuan desain**: kartu sambutan (`Selamat datang, …` + avatar
  inisial), grid KPI 2×2 dengan kotak ikon pastel 52dp dan ikon 28dp (bukan lagi teks kecil),
  kartu pendapatan navy, daftar **Servis Terbaru** dengan ikon kalender, dan **Peringatan Stok**
  dengan ikon peringatan + chip `Segera Restok`.
- **Ikon bottom navigation diganti vektor** (`material-icons-extended`): rumah, kunci pas,
  kotak inventaris, grup orang, dan satu orang — ukuran 26dp, item aktif memakai pill.
  Sebelumnya memakai glyph teks (`⌂ ⚙ ▣ ♙ ◉`) yang kecil dan tidak konsisten antar perangkat.
- Data tetap 100% dari server: angka pelanggan/kendaraan/servis/stok menipis, pendapatan bulan
  ini, dan daftar servis terbaru. Badge tren persen pada mockup **tidak** ditampilkan karena
  backend belum menyimpan data pembanding bulan sebelumnya (tidak dibuat-buat).
- Verifikasi emulator: KPI 2/2/1/0, pendapatan Rp 85.000, kartu "Kampas Rem" dengan
  `Stok: 2 · minimum 5` dan chip `Segera Restok`, nav 5 ikon terbaca.

- **Header Beranda diganti** dari kartu putih polos menjadi kartu navy bergradasi dengan bentuk
  dekoratif (lingkaran lembut + siluet mobil transparan), sapaan `Selamat datang, Nama!`, avatar
  oranye berisi inisial, dan chip tanggal berjalan berikon kalender. Subjudul top bar tidak lagi
  mengulang nama (`Ringkasan operasional bengkel`), jadi tidak ada teks ganda.


### Akun yang aktif di database saat ini (24 Desember 2026)

| Peran | Email | Kata sandi |
|---|---|---|
| Admin | `admin@pitstop.test` | `Admin12345` |
| Mekanik | `mekanik@pitstop.com` | `Mekanik12345` |

> `admin@pitstop.local` / `mekanik@pitstop.local` hanya ada di database hasil `npm run seed`
> (database baru). Di database `pitstop` yang dipakai sehari-hari, dua akun di atas yang ada.


---

### Audit validasi 24 Desember 2026 — diuji di emulator

Semua aturan diuji langsung lewat UI (bukan hanya API), dan dua masalah UX ditemukan:

| Uji di aplikasi | Hasil |
|---|---|
| Tambah Pengguna dengan email `ADMIN@pitstop.test` | ditolak, dialog menampilkan "Email sudah terdaftar" |
| Daftar akun dengan email yang sudah ada | ditolak, muncul "Email sudah terdaftar" |
| Tambah kendaraan plat `AB1234CD` (duplikat) | ditolak, "Nomor polisi sudah terdaftar" |
| Tambah sparepart SKU `OLI-10W40-001` (duplikat) | ditolak, "SKU sudah digunakan" |
| Tambah kategori "kampas rem" (duplikat) | ditolak, dialog menampilkan "Nama kategori sudah digunakan" |
| Form servis tanggal `2026-13-40` | ditolak, "Tanggal servis tidak valid" |

**Perbaikan UX:** dialog Tambah Pengguna dan Tambah Kategori dulu menaruh pesan error di
belakang dialog (baru terlihat setelah dialog ditutup). Sekarang `error` diteruskan ke dalam
dialog dan tampil tepat di bawah field, serta dibersihkan saat dialog dibuka/ditutup.

**Bukti reset bulanan di Beranda:** record servis Rp 85.000 diubah tanggalnya ke November →
Beranda menampilkan 0 servis / Rp 0 padahal daftar Servis Terbaru tetap menampilkan record
tersebut; dikembalikan ke 5 Des → Beranda kembali 1 servis / Rp 85.000. Kueri yang sama
dengan "hari ini" = 1 Jan 2027 menghasilkan 0 servis / Rp 0 — jadi reset otomatis terjadi
saat bulan berganti, tanpa menghapus data.


---

### Pemeriksaan akhir 24 Desember 2026 — semua fitur normal (di emulator)

Diuji dengan login Admin lalu Mekanik pada APK terbaru:

- **Admin:** Beranda (KPI 2/2/1/0, pendapatan Rp 85.000, servis terbaru) → Servis → Detail
  servis (foto bukti + Ganti Foto) → Sparepart → Edit → Kategori → Pelanggan → Kendaraan →
  Detail Kendaraan (spesifikasi modifikasi) → Pengguna → Profil → Ekspor CSV
  (berkas `pitstop-sparepart.csv` siap dibagikan). Semua terbuka tanpa error.
- **Mekanik:** hanya 2 tab (Sparepart, Kategori), tombol berubah menjadi "Perbarui Stok",
  Kategori berlabel "Daftar kategori (hanya baca)" tanpa tombol tambah; simpan perubahan stok
  berhasil. Logout Mekanik lalu login Admin kembali berjalan normal.

Tidak ada crash, tidak ada pesan "Terjadi kesalahan pada server", tidak ada data uji
tertinggal.
