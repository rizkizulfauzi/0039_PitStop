# PitStop Android Frontend

Aplikasi Android manajemen bengkel UMKM sesuai `PitStop_SRS_0039` v1.0.
Kotlin + Jetpack Compose, arsitektur **MVVM + Repository**, seluruh data dari REST API backend.

## Status implementasi

| Modul SRS | Status | Keterangan |
|---|---|---|
| 3.1 Autentikasi & sesi | Selesai | Login, registrasi (akun nonaktif), refresh token otomatis via OkHttp Authenticator, logout revoke, sesi di DataStore |
| 3.2 Manajemen pengguna | Selesai | Tab Pengguna: daftar, buat akun, aktivasi/nonaktivasi, ubah peran, hapus |
| 3.3 Kategori & sparepart | Selesai | CRUD kategori (Admin), inventaris sparepart + pencarian, filter stok menipis, badge Aman/Menipis/Habis |
| 3.4 Pelanggan & kendaraan | Selesai | CRUD pelanggan, kendaraan per pelanggan, `custom_specs` JSON key-value |
| 3.5 Riwayat servis | Selesai | Form servis (kendaraan, sparepart + qty, foto bukti), detail, hapus, stok dipotong server (409 bila kurang) |
| 3.6 Beranda & ekspor CSV | Selesai | Ringkasan KPI + peringatan stok + servis terbaru, ekspor CSV sparepart/servis lalu bagikan lewat Share Sheet |

Navigasi mengikuti SRS 4.1:

```text
Admin   : Beranda · Servis · Sparepart · Pelanggan · Pengguna
Mekanik : Sparepart · Kategori
```

Profil/keluar dapat diakses dari tautan **Akun** pada header.

## Menjalankan

1. Jalankan backend (`../Backend`), database `pitstop` sudah di-seed.
2. Emulator memakai `http://10.0.2.2:3000/api/v1/` (default `BuildConfig.API_BASE_URL`).
3. Perangkat fisik / `adb reverse`:

```bash
adb reverse tcp:3000 tcp:3000
./gradlew :app:installDebug -PpitstopApiUrl=http://127.0.0.1:3000/api/v1/
```

4. Build & verifikasi:

```bash
./gradlew :app:assembleDebug
```

Akun demo: `admin@pitstop.local / Admin12345` dan `mekanik@pitstop.local / Mekanik12345`.

## Struktur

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

## Catatan teknis

- `minSdk 26`, `targetSdk 35` (SRS 2.4).
- Foto bukti servis disimpan di `filesDir/photos` melalui `FileProvider`; server hanya menerima nama berkas (`photo_path`).
- CSV UTF-8 disimpan di `cacheDir/exports` lalu dibagikan lewat `FileProvider` + Share Sheet.
- Peran Mekanik hanya melihat tab Sparepart & Kategori, sesuai RBAC backend.

## Riwayat

Riwayat progres mingguan sebelumnya tetap tersimpan pada commit
`8cce1dc docs: restore full Android progress history` dan commit setelahnya.
