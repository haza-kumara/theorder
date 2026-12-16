# The Order — Aplikasi Pre-Order Kuliner (JavaFX 21)

**The Order** adalah aplikasi desktop Pre-Order (PO) kuliner berbasis Java (PBO) dengan antarmuka **JavaFX 21** yang mendukung dua peran pengguna: **Pelanggan** dan **Penjual**.

## Fitur Utama
- **Autentikasi & Role Polymorphism**: Pendaftaran dan login untuk `Pelanggan` (otomatis memiliki `Keranjang` dan saldo E-Wallet pribadi) serta `Penjual` (`Toko` dibuat di Dashboard).
- **Dashboard Penjual**: Buat toko, tambah/edit/hapus menu (`Makanan`, `Minuman`, `Kue` dengan prefix kode berbeda `MK`/`MN`/`KU`), buat/edit/hapus `JadwalPO` dengan kuota, dan update progres `StatusPesanan`.
- **Katalog Pelanggan**: Pilih toko dan jadwal PO aktif, pilih varian porsi makanan & ukuran minuman, keranjang belanja dengan perhitungan harga polymorphism (diskon 10% Makanan ≥ 10 pcs, tambahan biaya topping Kue), top-up saldo E-Wallet per pelanggan, checkout dengan validasi kuota & saldo, serta struk & riwayat pesanan.

---

## Prasyarat
- **JDK 21** (atau lebih baru). Cek dengan `java -version` dan `javac -version`.
- **OpenJFX 21 SDK** (tidak termasuk dalam Oracle JDK 21 bawaan).

---

## Panduan Download & Setup OpenJFX 21 SDK

Folder `lib/` dimasukkan ke `.gitignore` agar ukuran repositori GitHub tetap ringan. Setiap anggota tim cukup melakukan setup sekali:

1. Buka halaman resmi Gluon OpenJFX: **https://gluonhq.com/products/javafx/**
2. Pilih versi **JavaFX 21 LTS**, sesuai sistem operasi kamu (**Windows x64**, **macOS**, atau **Linux**), tipe **SDK**, lalu klik **Download**.
   - Link langsung Windows x64 (21.0.5): `https://download2.gluonhq.com/openjfx/21.0.5/openjfx-21.0.5_windows-x64_bin-sdk.zip`
3. Ekstrak file `.zip` tersebut ke folder `lib/` di root proyek sehingga strukturnya menjadi:
   ```text
   theorder/
   ├── lib/
   │   └── javafx-sdk-21.0.5/
   │       ├── bin/
   │       └── lib/   <-- berisi javafx.controls.jar, javafx.graphics.jar, dll.
   ├── src/
   └── bin/
   ```
4. Buat file `.vscode/launch.json` untuk menjalankan lewat **VS Code (F5)**:
   ```json
   {
       "version": "0.2.0",
       "configurations": [
           {
               "type": "java",
               "name": "Run The Order (JavaFX)",
               "request": "launch",
               "mainClass": "Main",
               "vmArgs": "--module-path \"${workspaceFolder}/lib/javafx-sdk-21.0.5/lib\" --add-modules javafx.controls"
           }
       ]
   }
   ```
   *(Sesuaikan nama folder `javafx-sdk-21.0.5` jika kamu mengunduh patch versi lain.)*

---

## Cara Compile & Menjalankan Lewat Terminal (Windows PowerShell)

### 1. Compile
```powershell
$files = Get-ChildItem -Path src -Recurse -Filter '*.java' | Select-Object -ExpandProperty FullName
javac --module-path "lib\javafx-sdk-21.0.5\lib" --add-modules javafx.controls -d bin $files
New-Item -ItemType Directory -Force -Path "bin\view\assets" | Out-Null
Copy-Item -Force "src\view\assets\*" "bin\view\assets\"
```

### 2. Jalankan Aplikasi
```powershell
java --module-path "lib\javafx-sdk-21.0.5\lib" --add-modules javafx.controls -cp bin Main
```

---

## Akun Demo (`DataAwal`)
| Role | Username | Password |
| :--- | :--- | :--- |
| Pelanggan (Budi) | `username` | `1234` |
| Penjual (Warung Makan Sari) | `sarisipenjual` | `12345` |
