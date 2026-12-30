# Weekly Progres RosokIn

🗓️ Week 1 (28 Nov 2026 – 4 Des 2026)
- **Inisialisasi & Draft SRS** ( `17e81be`, `3e39664` ): Pembuatan awal project RosokIn dan penyusunan draft SRS.
- **Revisi Final SRS** ( *belum di-commit, catatan awal Desember* ): Revisi akhir dokumen SRS di luar commit README.

🗓️ Week 2 (5 Des 2026 – 11 Des 2026)
- **Tidak ada progres** ( `-` ).

🗓️ Week 3 (12 Des 2026 – 18 Des 2026)
- **Tidak ada progres** ( `-` ).

🗓️ Week 4 (19 Des 2026 – 25 Des 2026)
- **Tidak ada progres** ( `-` ).

🗓️ Week 5 (26 Des 2026 – 29 Des 2026)
- **Gradle & Dependensi** ( `6c1db2d`, `0c2d612`, `96d4437`, `3dbe522`, `0d113f2`, `72358a0` ): Penambahan versi dan dependensi Navigation, ViewModel Compose, Material Icons Extended, Networking, Security Crypto, dan Play Services Location.
- **Resource String & Dimensi** ( `4cd4f69`, `d11d3ba`, `22917bb`, `3a15b7e`, `e918f1c`, `2064dc7`, `90619aa`, `287b2c3`, `2b3904d`, `a5cc86c`, `38766d6`, `9476352`, `1d53f64`, `9f7ebd2`, `e6fed07`, `a9ff491` ): Penambahan string auth, profil, navigasi, kategori, jadwal, pelaporan, antrean, timbangan, tanda terima, rekap, serta dimensi layout.

🗓️ Week 6 (30 Des 2026)
- **Manifest, App Container & Auth Session** ( `667381b`, `2f22de6`, `6f2059f`, `952179a`, `935c5c0`, `2f98d53`, `5011e75` ): Izin jaringan/lokasi/intent peta, `RosokInApp`, `AppContainer`, dan `TokenManager`.
- **Utilitas & Model Data** ( `96bc14d`, `0906ec5`, `210bbc9`, `00c4c78`, `d63cb22`, `48cad7c`, `2c59d9f`, `d66f58c`, `aefeced`, `00bfae7`, `4d83cae`, `5fa9959`, `d635a34`, `cb7edb8`, `37f8250`, `a8e9a4f`, `dbbd5d9` ): `DateTimeUtils`, `NetworkUtils`, `LocationHelper`, `Validators`, dan DTO API.
- **Networking & Repository** ( `8f35fa9`, `67bb160`, `6e47227`, `26ca386`, `7d1aab9`, `772af83`, `747d70b`, `e7e6eec`, `cf69302`, `8d0a9e6`, `04fbca8`, `96e7ed8`, `3b131ee`, `0ad315d`, `d97b4ef`, `04e9585`, `32ff779`, `6cb25b1` ): `ApiService`, `AuthInterceptor`, `RetrofitClient`, `TokenAuthenticator`, dan repository auth, kategori, koleksi/rekap, pickup, serta jadwal.
- **ViewModel & Tema** ( `9367668`, `b268e1e`, `baaf7fc`, `3567f3f`, `4d08620`, `80971dc`, `53f7a51`, `68e2bdc`, `f033a18`, `dfe4fce`, `893d711`, `6cf22b7`, `e0ae2e4` ): State dan aksi pada `AuthViewModel`, `CategoryViewModel`, `CollectionViewModel`, `PickupViewModel`, `ScheduleViewModel`, `Color.kt`, dan `Theme.kt`.
- **Komponen Global & Navigasi** ( `76c7235`, `213ad3b`, `0ea6256`, `c112761`, `3939813`, `dde0099`, `c4441b5`, `e34f9b6`, `0a0354c`, `66e9b17`, `fad68b5`, `f3c0c3e`, `fb4319b` ): Dialog pencatatan & tanda terima, komponen UI reusable, `RosokInNavGraph`, `WargaMainShell`, `AdminMainShell`, dan bottom bar.
- **Layar Auth, Profil, Beranda & Form Pickup** ( `1c0f97a`, `c3b1847`, `8f0c340`, `f3fff40`, `c04e30a`, `e21bf94`, `41c7e68`, `0c9c483`, `e1f9bb1`, `9aeb33e`, `c5a144d`, `ca6513c`, `1f33ec2`, `7665cda`, `94f6e00`, `0e89443`, `e8e521b`, `20d156d`, `ed938a6`, `e921466`, `b91585f`, `5f444af`, `1161569`, `0bf600d`, `0f0efda`, `3a17382`, `801dd41`, `87e7ede`, `a0184ab`, `bdbbf49`, `15e85ae`, `47a1f58`, `f9cb349`, `bd2ee97`, `8851ae1`, `27e974a`, `3207b76`, `eda037f`, `d103b1f`, `56f9f41`, `8b437c8`, `dceb6b6`, `24a61e0`, `e616e85`, `9edd09a` ): `LoginScreen`, `RegisterScreen`, `ProfileScreen`, `WargaHomeScreen`, dan `PickupFormScreen`.
- **Layar Admin, Jadwal, Riwayat, Rekap & MainActivity** ( `c734476`, `05da197`, `d770ba4`, `8f0d29e`, `a6c3f92`, `b2ca494`, `11c1e19`, `fde555e`, `99cb2ec`, `76ec6ee`, `915e38e`, `83cab66`, `d7cd8fb`, `e158bb0`, `5aa91b5`, `3704ad9`, `93cedcf`, `8d13004`, `784c3ea`, `d7c7b88`, `c64e8cc`, `ddd7707`, `6c7f7be`, `6a5f68a`, `cf46d8e`, `35d3050`, `d582f10`, `5ec8a2a`, `44f1921`, `6d9ffd9` ): `AdminQueueScreen`, `CategoryScreen`, `ScheduleScreen`, `WargaHistoryScreen`, `AdminRecapScreen`, dan `MainActivity`.
