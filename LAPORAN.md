# Laporan Refactor Toko Buku

**Nama:** Nathaniel Adelio
**NIM:** 2581035
**Tugas:** Refactor `TokoBukuKotor.java` agar memenuhi prinsip SOLID tanpa mengubah keluaran.

## Cara menjalankan

Buka folder ini di IntelliJ, lalu jalankan `main` di class `TokoBukuSolid` (`src/TokoBukuSolid.java`).

Keluaran program awal disimpan di `keluaran-asli.txt`. Pada setiap commit, keluaran program sudah saya bandingkan dengan berkas itu dan hasilnya sama persis.

## Riwayat commit

| Commit | Isi |
|---|---|
| 1 | `TokoBukuKotor.java` apa adanya + `keluaran-asli.txt` |
| 2 | S: class `Toko` dipecah per tanggung jawab |
| 3 | O: `switch`/`if` jenis buku dan metode bayar diganti polimorfisme |
| 4 | L: subclass tidak lagi melempar `UnsupportedOperationException` |
| 5 | I: peran dipecah menjadi `BisaDikirim` dan `BisaDiunduh` |
| 6 | D: `Kasir` menerima dependensi lewat constructor, `main` pindah ke `TokoBukuSolid`, `TokoBukuKotor.java` dihapus |
| 7 | Laporan ini |

---

## S — Single Responsibility Principle

**(a) Kode awal yang melanggar**

```java
class Toko {
    ArrayList<Buku> keranjang = new ArrayList<>();
    EmailSender email = new EmailSender();
    FileRiwayat riwayat = new FileRiwayat();

    int hitungOngkir(Buku b) { ... }
    int hargaAkhir(Buku b) { ... }
    String keterangan(Buku b) { ... }
    String namaMetode(String metode) { ... }
    int totalBayar(String metode, int totalBelanja) { ... }
    void checkout(String pelanggan, String alamatEmail, String metode) { ... }
    String formatRupiah(int angka) { ... }
}
```

**(b) Masalahnya**

Class `Toko` mengerjakan terlalu banyak hal sekaligus. Ia menyimpan isi keranjang, menghitung ongkir dan harga akhir, mengenal semua metode bayar, mencetak struk, menyimpan riwayat, mengirim email, dan memformat rupiah. Akibatnya ada banyak alasan berbeda untuk mengubah satu class yang sama. Contohnya, mengganti tampilan struk dan mengganti tarif ongkir sama-sama harus menyentuh `Toko`, sehingga perubahan kecil berisiko merusak bagian lain.

**(c) Hasil refactor**

- `Keranjang`: menyimpan buku, menjumlahkan total belanja dan total berat.
- `StrukPrinter`: hanya mencetak struk.
- `Kasir`: hanya mengatur alur checkout (hitung bayar, cetak, simpan riwayat, kirim notifikasi).
- `Rupiah`: satu-satunya tempat aturan format uang.
- `EmailSender`, `FileRiwayat`: masing-masing di berkasnya sendiri.

## O — Open/Closed Principle

**(a) Kode awal yang melanggar**

```java
int hargaAkhir(Buku b) {
    switch (b.jenis) {
        case "CETAK":
            return b.getHarga() + hitungOngkir(b);
        case "DIGITAL":
            return b.getHarga() * 80 / 100;
        case "AUDIO":
            return b.getHarga() * 90 / 100;
        default:
            return b.getHarga();
    }
}

int totalBayar(String metode, int totalBelanja) {
    if (metode.equals("TUNAI")) {
        return totalBelanja;
    } else if (metode.equals("TRANSFER")) {
        return totalBelanja + 2500;
    } else if (metode.equals("EWALLET")) {
        return totalBelanja * 98 / 100;
    }
    return totalBelanja;
}
```

**(b) Masalahnya**

Setiap kali toko menambah jenis buku baru (misalnya buku komik) atau metode bayar baru (misalnya QRIS), saya harus membuka dan mengubah kode lama: `hargaAkhir`, `keterangan`, `namaMetode`, `totalBayar`, dan pengecekan `jenis` di `checkout`. Kode yang sudah berjalan benar terpaksa diedit, dan kalau satu `case` terlupa, program tetap jalan tetapi hasilnya salah (jatuh ke `default`). Jenis buku dan metode bayar juga hanya berupa `String`, jadi salah ketik seperti `"EWALET"` tidak ketahuan saat compile.

**(c) Hasil refactor**

- `Buku` menjadi abstract class dengan method `hargaAkhir()` dan `keterangan()`.
- `BukuCetak`, `BukuDigital`, `BukuAudio` masing-masing menentukan harga akhir dan keterangannya sendiri. Field `jenis` dihapus.
- Interface `MetodeBayar` (`nama()`, `totalBayar()`) dengan implementasi `Tunai`, `Transfer`, `EWallet`.

Sekarang jenis buku atau metode bayar baru cukup ditambah sebagai class baru, tanpa mengubah class yang sudah ada.

## L — Liskov Substitution Principle

**(a) Kode awal yang melanggar**

```java
public int getBeratGram() {
    if (!jenis.equals("CETAK")) {
        throw new UnsupportedOperationException(judul + " tidak punya berat");
    }
    return beratGram;
}

public String linkUnduh() {
    ...
    throw new UnsupportedOperationException(judul + " tidak bisa diunduh");
}
```

**(b) Masalahnya**

`Buku` berjanji lewat `Produk` bahwa setiap buku punya `getBeratGram()`, `linkUnduh()`, dan `getDurasiMenit()`. Kenyataannya, buku digital akan melempar exception kalau ditanya beratnya, dan buku cetak akan melempar exception kalau diminta link unduhnya. Jadi sebuah buku tidak bisa dipakai dengan aman di semua tempat yang menerima `Produk`. Pemanggil harus tahu dulu jenis bukunya supaya program tidak crash. Itu artinya janji di tipe induk tidak bisa dipercaya.

**(c) Hasil refactor**

- Method yang melempar `UnsupportedOperationException` dihapus seluruhnya.
- `getBeratGram()` hanya ada di `BukuCetak`; `linkUnduh()` hanya ada di `BukuDigital` dan `BukuAudio`.
- `Buku` hanya menjanjikan hal yang benar-benar dimiliki semua buku: judul, penulis, harga, harga akhir, dan keterangan. Setiap subclass bisa menggantikan `Buku` tanpa kejutan.

## I — Interface Segregation Principle

**(a) Kode awal yang melanggar**

```java
interface Produk {
    String getJudul();
    String getPenulis();
    int getHarga();
    int getBeratGram();      // hanya masuk akal untuk buku cetak
    String linkUnduh();      // hanya masuk akal untuk buku digital & audio
    int getDurasiMenit();    // hanya masuk akal untuk buku audio
}
```

**(b) Masalahnya**

`Produk` adalah interface gemuk. Setiap class yang mengimplementasikannya dipaksa menyediakan method yang tidak relevan baginya, dan ujung-ujungnya diisi exception. Pengguna interface juga tidak bisa meminta "beri saya semua yang bisa dikirim" saja. Mereka harus memeriksa jenis buku satu per satu (`b.jenis.equals("CETAK")`) sebelum memanggil method yang aman.

**(c) Hasil refactor**

- `BisaDikirim` (`getBeratGram()`): diimplementasikan oleh `BukuCetak`.
- `BisaDiunduh` (`linkUnduh()`): diimplementasikan oleh `BukuDigital` dan `BukuAudio`.
- `PencatatPeran`: setiap buku mendaftarkan perannya sendiri ke `Keranjang` lewat `daftarkanPeran()`. Keranjang lalu menyimpan daftar `BisaDikirim` dan `BisaDiunduh` secara terpisah.
- `StrukPrinter` cukup memakai `keranjang.totalBerat()` dan `keranjang.getUnduhan()`, tanpa `instanceof` dan tanpa memeriksa jenis buku.
- Interface `Produk` dihapus, karena bagian umumnya sudah ada di `Buku`.

## D — Dependency Inversion Principle

**(a) Kode awal yang melanggar**

```java
class Toko {
    ArrayList<Buku> keranjang = new ArrayList<>();
    EmailSender email = new EmailSender();
    FileRiwayat riwayat = new FileRiwayat();
    ...
}
```

**(b) Masalahnya**

Class tingkat tinggi yang memproses checkout langsung membuat sendiri class detailnya dengan `new`. Ia terikat ke `EmailSender` dan `FileRiwayat`. Kalau toko ingin mengirim notifikasi lewat WhatsApp atau menyimpan riwayat ke database, kode checkout harus diubah. Checkout juga sulit diuji, karena tidak bisa diberi pengganti palsu yang tidak benar-benar mengirim email.

**(c) Hasil refactor**

- Interface `PenyimpanRiwayat` (diimplementasikan `FileRiwayat`) dan `PengirimNotifikasi` (diimplementasikan `EmailSender`).
- `Kasir` menerima `StrukPrinter`, `PenyimpanRiwayat`, dan `PengirimNotifikasi` lewat constructor, dan tidak memanggil `new` sendiri.
- `TokoBukuSolid.main` adalah satu-satunya tempat object-object itu dirakit dengan `new`.

---

## Bagian yang sengaja tidak diberi abstraksi (YAGNI/KISS)

Tidak semua hal perlu dijadikan interface. `StrukPrinter` sengaja tetap class biasa, karena saat ini hanya ada satu bentuk struk (teks ke layar). Tugas juga hanya mewajibkan interface untuk riwayat dan notifikasi, jadi interface `Printer` hanya akan menambah berkas tanpa manfaat nyata. `Rupiah` cukup berupa satu method statis, karena format uang tidak punya variasi. Aturan ongkir (Rp5.000 per 500 gram) tetap di dalam `BukuCetak` dan tidak dipecah menjadi strategi ongkir tersendiri, karena hanya buku cetak yang memakainya dan aturannya cuma satu. `Keranjang` juga tidak saya beri interface, dan saya tidak membuat factory untuk membuat buku. Interface `Produk` saya hapus, karena abstract class `Buku` sudah cukup. Kalau nanti benar-benar ada kebutuhan baru, misalnya struk PDF atau tarif ongkir berbeda per kurir, barulah abstraksi itu ditambahkan. Sebelum itu, kode yang sederhana lebih mudah dibaca dan dirawat.
