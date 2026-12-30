# EventGears — Sistem Peminjaman Alat Kepanitiaan

Repositori proyek akhir mata kuliah Pengembangan Aplikasi Mobile (PAM) **EventGears** (`0094_EventGears`). Aplikasi dibangun menggunakan **Kotlin**, **Jetpack Compose (Material 3)**, **Navigation Compose**, arsitektur **MVVM** (`ViewModel`, `StateFlow`, `Repository`), **Retrofit 2 + OkHttp + Gson + Coil**, **Supabase** (Auth JWT, PostgREST, PostgreSQL Cloud), dan **Local File Storage** (tanpa Room Database), selaras dengan dokumen SRS.

---

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **EventGears** yang direkonstruksi secara riil berdasarkan riwayat git commit:

**🗓️ Pertemuan 9 (9 November 2026 - 15 November 2026)**
* **Penyusunan SRS & Perancangan Sistem** ( `575961e` ): Initial commit repositori proyek **EventGears** beserta penetapan perancangan sistem, arsitektur MVVM berbasis Jetpack Compose dan Supabase (Auth JWT, PostgREST, PostgreSQL Cloud) serta Local File Storage, dan rancangan 4 model data utama sesuai SRS.

**🗓️ Pertemuan 10 (16 November 2026 - 22 November 2026)**
* **Inisialisasi Proyek & Setup Dependensi** ( `fb07963` ): Konfigurasi dependensi Navigation Compose, Retrofit 2, OkHttp, Gson, Coroutines, dan Coil pada `build.gradle.kts` untuk mendukung komunikasi jaringan, manajemen state, dan pratinjau komponen UI di Jetpack Compose.
* **Struktur Paket MVVM & Model Data** ( `5c67943` , `df2919f` , `98782da` , `1ccab3d` ): Penambahan model data `User` & `UserRole` (`ADMIN` dan `USER`), `Equipment` untuk katalog inventaris, `RentalRequest` & `RentalStatus` (`PENDING`, `APPROVED`, `REJECTED`, `RETURNED`), serta `ReturnVerification` sesuai skema SRS.


**🗓️ Pertemuan 11 (23 November 2026 - 3 Desember 2026)**
- **Revisi Arsitektur Backend & Finalisasi Diagram SRS (v0.2)**: Pembaruan rancangan sistem dari akses Supabase langsung ke REST API mandiri **Express.js (Node.js, JWT & bcrypt)** dengan database **PostgreSQL (Supabase)**, penyusunan *Use Case Diagram*, *6 Activity Diagram*, serta *Physical ERD/RAT* 4 tabel utama (`users`, `equipments`, `loan_requests`, `return_verifications`).
- **Skema Database & Inisialisasi Backend Express.js**: Penambahan skrip migrasi tabel PostgreSQL (`backend/schema.sql`) beserta struktur awal server REST API Express.js (`backend/package.json`, `backend/.env.example`, `backend/src/server.js`).

🗓️ Pertemuan 12 (4 Desember 2026 - 17 Desember 2026)

**Backend REST API (`0094_API_EventGears`)**
- **Modul 1 — Autentikasi JWT & RBAC:** Pembuatan middleware verifikasi JWT & pembatasan hak akses (`src/middlewares/authMiddleware.js`), serta controller & route autentikasi (`register`, `login`, `GET /api/auth/me`) menggunakan `bcrypt` dan `jsonwebtoken`.
- **Modul 2 — Katalog & Manajemen Inventaris Alat:** Pembuatan CRUD inventaris alat (`src/controllers/equipmentController.js`, `src/routes/equipmentRoutes.js`) dengan dukungan filter pencarian nama (`?search=`), kategori (`?category=`), serta validasi stok khusus Admin.
- **Modul 3 — Pengajuan & Persetujuan Peminjaman:** Pembuatan endpoint `loan_requests` (`src/controllers/loanController.js`, `src/routes/loanRoutes.js`) untuk pengajuan, pembatalan `PENDING`, penolakan, dan persetujuan (*Approve*) menggunakan transaksi database atomik (`BEGIN`/`COMMIT`/`ROLLBACK`) yang otomatis mengurangi `available_stock`.
- **Modul 4 — Verifikasi Pengembalian Alat & Seeding Database:** Pembuatan endpoint verifikasi pengembalian (`src/controllers/returnController.js`, `src/routes/returnRoutes.js`) dengan pemulihan stok otomatis untuk kondisi `BAIK`/`RUSAK_RINGAN`, penambahan skrip data awal (`database/seed.js`), serta dokumentasi API pada `README.md`.

**Android Studio (`0094_EventGears`)**
- **Konfigurasi Jaringan & Model Data Autentikasi:** Penambahan izin `INTERNET` dan `usesCleartextTraffic="true"` pada `AndroidManifest.xml`, serta pembaruan data class autentikasi (`User.kt`, `LoginRequest`, `RegisterRequest`, `AuthResponse`, `ProfileResponse`).
- **Lapisan Network & Session Management:** Pembuatan `SessionManager.kt` (`SharedPreferences`) untuk penyimpanan token JWT dan role pengguna, serta konfigurasi `RetrofitClient.kt` (base URL `http://10.0.2.2:3000/`) dan `ApiService.kt` untuk endpoint autentikasi.
- **Repository & ViewModel Autentikasi:** Pembuatan `AuthRepository.kt` (penghubung `ApiService` dengan `SessionManager` beserta *error parsing* JSON) dan `AuthViewModel.kt` dengan manajemen *state* `AuthUiState` (`Idle`, `Loading`, `Success`, `Error`).
- **Antarmuka & Navigasi Autentikasi:** Pembuatan layar `LoginScreen.kt` dan `RegisterScreen.kt` (Material 3 Compose dengan pilihan peran `USER` / `ADMIN`), serta konfigurasi alur navigasi pada `AppNavigation.kt` dan `MainActivity.kt` (auto-login berbasis sesi token).

## Update 
- Rapikan riwayat commit ke identitas `NatasyaAlia` untuk repositori kerja sama sebelumnya.
- Lanjutkan integrasi dan pengujian **EventGears** (`com.example.eventgears`) dengan REST API (`http://192.168.1.17:3000/api`).
- Catatan debugging Logcat: investigasi crash `SIGABRT` pada `RenderThread` (mode grafis emulator/clean install), format tanggal `YYYY-MM-DD`, serta penyelarasan kolom `loan_requests` (`borrow_date`, `admin_notes`).


## Pembaruan Terakhir (29 Desember 2026)
- **Model (`RentalRequest.kt`)**: Memindahkan field `return_notes` dan `return_condition` ke dalam `data class RentalRequest` (sebelumnya keliru berada di `CreateLoanRequest`).
- **Daftar Peminjaman (`LoanListScreen.kt`)**: Menghapus duplikasi kode dalam satu file, menambahkan pencarian untuk `returnNotes` dan `returnCondition`, serta menampilkan label catatan dinamis (**Catatan Pengembalian** saat status `RETURNED`, **Catatan Admin** untuk status lainnya).
- **Detail Peminjaman (`DetailLoanScreen.kt`)**: Menambahkan `StatusInfoBanner`, kartu catatan verifikasi pengembalian, serta helper `internal` `LoanDatePickerDialog`, `validateLoanDateRange`, `todayStartUtcMillis`, dan `formatUtcMillisToIsoDate` untuk validasi rentang tanggal pinjam/kembali.
- **Autentikasi (`LoginScreen.kt`)**: Mengembalikan kode `LoginScreen` yang sebelumnya tertimpa `LoanListScreen` (penyebab error `Conflicting overloads`), menyesuaikannya dengan `authViewModel.uiState` serta `resetState()`, dan menghapus `@OptIn` yang tidak diperlukan.

## Pembaruan Terakhir (Finish)

- **Penyeragaman UI Tema Royal Blue:** Seluruh layar utama (`HomeScreen`, `DetailEquipmentScreen`, `LoanListScreen`, `DetailLoanScreen`, `FormLoanScreen`, `FormEquipmentScreen`, dan `ReturnHistoryScreen`) sudah menggunakan tema Royal Blue (`#1E40AF` – `#2563EB`) dengan latar biru lembut (`#EFF6FF`), kartu putih bersih, dan format tanggal yang lebih rapi.
- **Integrasi Gambar Peralatan Lokal:** Menambahkan aset gambar ke `res/drawable/` (`ht.png`, `kamera.png`, `layarproyektor.png`, `lighting.png`, `proyektor.png`, `soundportable.png`) dan menyesuaikan logika pemetaan `getEquipmentImageRes` di `HomeScreen.kt` (termasuk perbaikan konflik kata `"lighting"` vs `"ht"`).
- **Penyederhanaan Filter Status Peminjaman:** Menghapus chip filter **Dibatalkan** (`CANCELLED`) di `LoanListScreen.kt` sehingga filter yang tampil menjadi **Semua**, **Menunggu**, **Disetujui**, **Ditolak**, dan **Dikembalikan**.
- **Finalisasi & Pengujian:** Seluruh fitur utama (inventaris, pengajuan peminjaman, persetujuan/penolakan admin, verifikasi pengembalian, serta *switch mode* Admin ↔ Panitia) sudah diuji dan berjalan sesuai SRS.