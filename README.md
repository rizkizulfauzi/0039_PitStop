# PitStop Android Frontend

UI prototype aplikasi manajemen bengkel berdasarkan `PitStop Workshop App UI Storyboard.png`.

## Progres minggu ini

**Status:** Auth dan Customer CRUD terhubung API. Kendaraan memiliki list API reachable dari Pelanggan.

### Progress Mingguan — 3 Desember 2026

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
