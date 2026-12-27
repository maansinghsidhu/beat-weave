# Kebijakan Privasi — BeatWeave

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Aplikasi:** BeatWeave (`com.northfield.beatweave`)  
**Kontak Dukungan:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. Arsitektur Offline-First & Tanpa Akun Paksa
BeatWeave dirancang untuk beroperasi **100% secara offline** secara default. Novel, kartu beat Blake Snyder, grafik hubungan karakter, timer word-sprint, dan rentetan menulis Anda disimpan secara lokal di perangkat Anda dalam database Room SQLite di perangkat dan preferensi Jetpack DataStore. BeatWeave tidak memerlukan **pembuatan akun wajib** dan menampilkan **nol iklan pihak ketiga**.

## 2. Kebijakan Izin
BeatWeave meminta **nol izin runtime sensitif** (tanpa lokasi, mikrofon, kontak, atau izin penyimpanan persisten). Saat Anda memilih untuk memindai kartu indeks fisik atau mengimpor/mengekspor file naskah, BeatWeave menggunakan Pemilih Foto sistem bebas izin (`PickVisualMedia`) dan Kerangka Akses Penyimpanan (`OpenDocument` / `FileProvider`) sehingga hanya file atau gambar persis yang Anda pilih secara eksplisit yang dapat diakses.

## 3. Login Google Opsional & Sinkronisasi Cloud (Pro)
Jika Anda secara opsional masuk dengan Google di **Studio Vault**, BeatWeave menggunakan Google Credential Manager dan Firebase Authentication (tenant Identity Platform `beat-weave-kc2dx`) untuk mengautentikasi akun Anda dan menyinkronkan catatan cerita Anda (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, preferensi, dan ringkasan audit AI) ke database Cloud Firestore yang diisolasi tenant (`beat-weave`) di bawah jalur pengguna pribadi Anda `/users/{uid}/`. Anda dapat keluar atau melanjutkan secara offline kapan saja.

## 4. Auditor Kontinuitas Gemini 2.5 Flash Opsional (Pro)
Ketika Anda secara eksplisit memanggil **Run Beat-Gap Audit** atau **Scan Index Card**, BeatWeave mengirimkan JSON lembar beat Anda saat ini atau gambar kartu indeks yang dipilih ke Firebase AI Logic Google (`gemini-2.5-flash`) semata-mata untuk mengembalikan diagnosis kontinuitas atau mentranskripsikan kartu Anda. Saat offline atau tidak dikonfigurasi, BeatWeave menjalankan diagnosis struktural lokal deterministik di perangkat tanpa mentransmisikan data.

## 5. Google Play Billing
Langganan opsional (`beatweave_pro_monthly`, `beatweave_pro_yearly`) dan pembukaan kunci seumur hidup (`beatweave_pro_lifetime`) diproses secara eksklusif oleh Google Play Billing. Northfield Software LTD tidak pernah menerima atau menyimpan detail kartu pembayaran Anda.

## 6. Retensi & Penghapusan Data
Data cerita lokal tetap berada di perangkat Anda hingga Anda menghapus proyek atau menghapus instalasi aplikasi. Untuk meminta penghapusan catatan Firestore yang disinkronkan ke cloud opsional, hubungi `maanindersinghsidhu@gmail.com`.
