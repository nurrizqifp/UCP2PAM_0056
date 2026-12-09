# TernakKU

Aplikasi mobile Android untuk mengelola **Katalog Ternak**: mencatat hewan, harga, umur, dan status penjualannya dalam satu tempat. Dibangun dengan Kotlin dan Jetpack Compose, terhubung ke RESTful API Node.js/Express dan MySQL yang diamankan dengan JSON Web Token (JWT).

Proyek ini dikerjakan untuk **UCP 2 Pemrograman Aplikasi Mobile (PAM) 2026**.

| | |
|---|---|
| Nama | `Nur Rizqi Febriansyah Putra` |
| NIM | `20240140056` |
| Kelas | `B` |

## Daftar Isi

- [Fitur](#fitur)
- [Teknologi](#teknologi)
- [Arsitektur](#arsitektur)
- [Struktur Folder](#struktur-folder)
- [Autentikasi JWT](#autentikasi-jwt)
- [Endpoint API](#endpoint-api)
- [Validasi Input](#validasi-input)
- [Cara Menjalankan](#cara-menjalankan)
- [Desain Antarmuka](#desain-antarmuka)
- [Branch Repository](#branch-repository)

## Fitur

**Akun**
- Daftar akun baru (username, email, password) dengan validasi.
- Login dan sesi tersimpan: aplikasi langsung membuka katalog saat dibuka kembali.
- Keluar dari akun dengan konfirmasi.
- Otomatis kembali ke halaman login bila token tidak ada atau sudah kedaluwarsa.

**Katalog Ternak (CRUDS)**
- **Create**: catat ternak baru lewat form (nama, jenis, tanggal lahir, harga, status).
- **Read**: daftar ternak terbaru, ringkasan jumlah ekor, jumlah tersedia, dan nilai stok, serta kartu detail per hewan dengan umur otomatis.
- **Update**: ubah data hewan, atau tandai terjual dan kembalikan ke tersedia dengan satu ketukan.
- **Delete**: hapus data dengan dialog konfirmasi.
- **Search**: cari berdasarkan nama atau jenis, ditambah filter Semua, Tersedia, dan Terjual.
- Tarik layar ke bawah untuk memuat ulang data.

**Penanganan error**
- Pesan error dari backend ditampilkan apa adanya, termasuk daftar kesalahan validasi.
- Pesan khusus saat server tidak dapat dihubungi, dengan tombol coba lagi.
- Keadaan kosong, memuat, dan gagal ditangani di setiap layar.

## Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa | Kotlin |
| Antarmuka | Jetpack Compose, Material 3 |
| Arsitektur | MVVM (ViewModel, StateFlow, Repository) |
| Navigasi | Navigation Compose |
| Jaringan | Retrofit, Gson, OkHttp (logging dan interceptor) |
| Penyimpanan sesi | DataStore Preferences |
| Backend | Node.js, Express, Sequelize, MySQL, JWT, bcrypt |
| Versi | minSdk 26, targetSdk 34, JDK 17 |

## Arsitektur

Aplikasi memakai pola **MVVM** dengan satu arah aliran data.

```
Screen (Compose)  <--- StateFlow<UiState> ---  ViewModel  ---> Repository ---> ApiService (Retrofit)
      |                                                              |
      +------------------- aksi pengguna ---------------------------+      DataStore (token)
```

- **Screen** hanya menampilkan `UiState` dan meneruskan aksi pengguna.
- **ViewModel** menyimpan state, memvalidasi input, dan memanggil repository.
- **Repository** menjadi satu sumber data. `HewanRepository` menyimpan cache `StateFlow`, dan setiap tambah, ubah, atau hapus langsung memperbarui cache itu. Akibatnya daftar dan detail selalu sinkron tanpa muat ulang manual.
- **safeCall** membungkus semua panggilan jaringan menjadi `Result`, lalu menerjemahkan error backend menjadi pesan yang mudah dibaca.
- **Injeksi dependensi** dilakukan manual lewat class `TernakApp` dan `AppViewModelProvider`.

## Struktur Folder

```
app/src/main/java/com/example/ternakku/
├── MainActivity.kt
├── TernakApp.kt                     # penampung dependensi
├── data/
│   ├── local/SessionManager.kt      # token JWT di DataStore
│   ├── remote/                      # ApiService, Dto, AuthInterceptor, NetworkModule
│   └── repository/                  # AuthRepository, HewanRepository, SafeCall
├── ui/
│   ├── AppViewModelProvider.kt
│   ├── navigation/NavGraph.kt       # rute dan penjaga sesi
│   ├── theme/Theme.kt               # warna dan tipografi
│   ├── components/                  # komponen bersama (Ledger, Livestock)
│   ├── auth/                        # Login dan Register
│   └── hewan/
│       ├── list/                    # Katalog Ternak
│       ├── detail/                  # Kartu ternak
│       └── form/                    # Tambah dan ubah
└── util/Format.kt                   # format rupiah, tanggal, umur
app/src/main/res/drawable/           # ilustrasi hewan (vector drawable)
```

Rute navigasi:

| Rute | Layar |
|---|---|
| `login?registered={registered}` | Login |
| `register` | Daftar akun |
| `hewan` | Katalog Ternak |
| `hewan/{id}` | Kartu ternak |
| `hewan/form?id={id}` | Form tambah (`id=-1`) atau ubah |

## Autentikasi JWT

1. Pengguna login, backend mengembalikan `token` dan data pengguna.
2. `SessionManager` menyimpan token di DataStore, sehingga bertahan setelah aplikasi ditutup.
3. `AuthInterceptor` menempelkan header `Authorization: Bearer <token>` pada setiap request.
4. Middleware backend memeriksa token pada semua endpoint `/hewan`:
   - tanpa token: **401**
   - token salah atau kedaluwarsa: **403**
5. Bila aplikasi menerima 401 atau 403 dari endpoint yang dilindungi, interceptor menghapus sesi dan `NavGraph` mengarahkan pengguna kembali ke halaman login.

Dua lapis keamanan: *authentication* (login dan penerbitan token) dan *authorization* (middleware yang memeriksa token sebelum data diakses).

## Endpoint API

Base URL: `http://<host>:3000/api/v1`

| Method | Endpoint | Token | Keterangan |
|---|---|---|---|
| POST | `/auth/register` | tidak | Daftar akun baru |
| POST | `/auth/login` | tidak | Login, mengembalikan token |
| GET | `/hewan` | ya | Semua hewan, terbaru lebih dulu |
| GET | `/hewan/:id` | ya | Satu hewan |
| POST | `/hewan` | ya | Tambah hewan |
| PUT | `/hewan/:id` | ya | Ubah hewan |
| DELETE | `/hewan/:id` | ya | Hapus hewan |

Contoh body tambah hewan:

```json
{
  "nama": "Si Belang",
  "jenis": "sapi",
  "tanggal_lahir": "2024-09-04",
  "harga": 18500000,
  "status": "tersedia"
}
```

Backend: https://github.com/PascalPPshaa/ternak-be

## Validasi Input

Aturan di aplikasi disamakan dengan backend, sehingga kesalahan terlihat sebelum request dikirim.

| Input | Aturan |
|---|---|
| Username | wajib, minimal 3 karakter, tanpa spasi |
| Email | format email yang valid |
| Password | minimal 8 karakter |
| Nama dan jenis hewan | wajib diisi |
| Tanggal lahir | wajib, format `YYYY-MM-DD`, tidak boleh di masa depan |
| Harga | angka lebih dari 0 |
| Status | `tersedia` atau `terjual` |

## Cara Menjalankan

### 1. Jalankan backend

```bash
git clone https://github.com/PascalPPshaa/ternak-be.git
cd ternak-be
npm install
```

Buat file `.env` (nama variabel database ada di `src/config/database.js`). Yang wajib ada:

```
PORT=3000
JWT_SECRET=isi_dengan_teks_acak
```

Pastikan MySQL aktif, lalu jalankan:

```bash
npm run dev
```

Cek `http://localhost:3000/health`, responsnya harus berstatus `UP`.

### 2. Jalankan aplikasi Android

1. Buka folder proyek ini di **Android Studio** (JDK 17), tunggu Gradle Sync selesai.
2. Atur alamat backend pada `app/build.gradle.kts`:

   ```kotlin
   // Emulator Android (localhost laptop = 10.0.2.2)
   buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:3000/api/v1/\"")
   // HP fisik: pakai IP laptop pada Wi-Fi yang sama
   // buildConfigField("String", "BASE_URL", "\"http://192.168.1.10:3000/api/v1/\"")
   ```
3. Jalankan di emulator atau perangkat (**Run > Run 'app'**).
4. Daftar akun baru, login, lalu mulai mencatat ternak.

### Masalah umum

| Gejala | Penyebab dan solusi |
|---|---|
| Tidak bisa terhubung ke server | Backend belum jalan, atau `BASE_URL` salah. Emulator memakai `10.0.2.2`, HP fisik memakai IP laptop dan port 3000 harus diizinkan firewall |
| `Cleartext HTTP traffic not permitted` | Pastikan `usesCleartextTraffic="true"` ada di `AndroidManifest.xml` |
| Terlempar ke login terus | Token ditolak server. Periksa `JWT_SECRET` backend lalu login ulang |
| Gagal build karena versi | Sesuaikan versi Android Gradle Plugin dan Kotlin dengan Android Studio yang dipakai |

## Desain Antarmuka

Tampilan sengaja tidak memakai gaya Material bawaan. Konsepnya **katalog ternak ala buku catatan kandang**:

- Warna kertas krem, tinta hijau zaitun, merah lumbung untuk status terjual, dan kuning ocre untuk anting telinga.
- Huruf serif untuk judul dan nama hewan, monospace untuk label, nomor lot, dan harga.
- Input hanya bergaris bawah, sudut hampir tajam, tanpa bayangan dan gradien.
- Setiap hewan punya ilustrasi sesuai jenis (sapi, kambing, domba, kerbau, ayam, bebek) dan anting telinga bernomor lot. Hewan yang sudah terjual tampil abu-abu dengan cap miring "TERJUAL".
- Adegan kandang pada halaman login dan pagar kayu sebagai pembatas.

Palet warna:

| Nama | Hex | Fungsi |
|---|---|---|
| Paper | `#F2EDE2` | latar |
| Ink | `#1F2A17` | teks dan tombol utama |
| Barn | `#8E2C1D` | error dan status terjual |
| Pasture | `#3E5A2A` | status tersedia |
| Ochre | `#D9A441` | anting telinga |
| Hay | `#E8DCB0` | alas ilustrasi |

## Branch Repository

| Branch | Isi |
|---|---|
| `main` | source code aplikasi mobile Kotlin (repositori ini) |
| `backend` | source code RESTful API Node.js/Express |
