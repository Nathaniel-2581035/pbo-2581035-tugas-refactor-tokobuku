# Laporan Refactor Toko Buku

Nama: Nathaniel Adelio
NIM: 2581035

Tugas ini adalah merapikan `TokoBukuKotor.java` supaya sesuai prinsip SOLID, tapi keluarannya tidak boleh berubah sedikit pun. Program akhirnya dijalankan dari `main` di `src/TokoBukuSolid.java`.

Keluaran program awal saya simpan di `keluaran-asli.txt`. Setiap selesai satu commit, saya jalankan lagi programnya dan saya cocokkan dengan file itu. Hasilnya selalu sama.

Urutan pengerjaannya saya buat satu commit per prinsip:

1. Commit pertama berisi `TokoBukuKotor.java` apa adanya.
2. S: class `Toko` dipecah.
3. O: `switch` dan `if` untuk jenis buku dan metode bayar diganti polimorfisme.
4. L: menghapus method yang melempar `UnsupportedOperationException`.
5. I: membuat interface `BisaDikirim` dan `BisaDiunduh`.
6. D: dependensi `Kasir` masuk lewat constructor, `main` pindah ke `TokoBukuSolid`, lalu `TokoBukuKotor.java` dihapus.
7. Laporan ini.

## S (Single Responsibility Principle)

Kode awal:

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

Menurut saya `Toko` ini kerjanya kebanyakan. Satu class mengurus keranjang, hitung ongkir, harga akhir, metode bayar, cetak struk, simpan riwayat, kirim email, sampai format rupiah. Jadi kalau nanti tampilan struk mau diganti, saya harus buka class yang sama dengan class yang menghitung ongkir. Perubahan kecil di satu bagian bisa saja merusak bagian lain yang sebenarnya tidak ada hubungannya.

Setelah dipecah:

- `Keranjang` menyimpan buku dan menghitung total belanja serta total berat.
- `StrukPrinter` cuma mencetak struk.
- `Kasir` mengatur urutan checkout: hitung bayar, cetak, simpan riwayat, kirim notifikasi.
- `Rupiah` jadi satu-satunya tempat format uang.
- `EmailSender` dan `FileRiwayat` sekarang punya file sendiri.

## O (Open/Closed Principle)

Kode awal:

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

Masalahnya kelihatan kalau toko mau menambah sesuatu. Misalnya ada buku komik atau metode bayar QRIS. Saya harus mengedit `hargaAkhir`, `keterangan`, `namaMetode`, `totalBayar`, dan pengecekan `jenis` di `checkout`, padahal semua kode itu sudah berjalan benar. Kalau ada satu `case` yang lupa ditambah, program tidak error, tapi diam-diam masuk ke `default` dan hasilnya salah. Jenis buku dan metode bayar juga cuma `String`, jadi salah ketik seperti `"EWALET"` baru ketahuan waktu program jalan.

Yang saya ubah: `Buku` saya jadikan abstract class dengan method `hargaAkhir()` dan `keterangan()`. `BukuCetak`, `BukuDigital`, dan `BukuAudio` mengisi method itu sesuai aturannya masing-masing, jadi field `jenis` tidak perlu lagi. Untuk pembayaran saya buat interface `MetodeBayar` (`nama()` dan `totalBayar()`) dengan class `Tunai`, `Transfer`, dan `EWallet`. Sekarang kalau ada jenis buku atau metode bayar baru, cukup tambah class baru tanpa mengubah class yang lama.

## L (Liskov Substitution Principle)

Kode awal:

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

Lewat `Produk`, setiap buku seolah-olah punya berat, link unduh, dan durasi. Kenyataannya tidak begitu. Buku digital yang ditanya beratnya malah melempar exception, dan buku cetak juga crash kalau diminta link unduh. Akibatnya buku tidak bisa dipakai dengan aman di semua tempat yang menerima `Produk`. Pemanggil harus cek jenisnya dulu, artinya janji dari tipe induknya tidak bisa dipegang.

Perbaikannya: semua method yang melempar `UnsupportedOperationException` saya hapus. `getBeratGram()` sekarang hanya ada di `BukuCetak`, sedangkan `linkUnduh()` hanya ada di `BukuDigital` dan `BukuAudio`. Isi `Buku` tinggal hal yang memang dimiliki semua buku, yaitu judul, penulis, harga, harga akhir, dan keterangan. Jadi subclass mana pun bisa dipakai sebagai `Buku` tanpa tiba-tiba crash.

## I (Interface Segregation Principle)

Kode awal:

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

`Produk` ini terlalu gemuk. Setiap class yang mengimplementasikannya dipaksa punya method yang tidak cocok untuknya, dan akhirnya diisi exception. Dari sisi pemakai juga repot, karena tidak ada cara untuk langsung mengambil "buku yang bisa dikirim saja". Setiap kali harus cek `b.jenis.equals("CETAK")` dulu.

Solusi saya adalah memecahnya jadi dua interface kecil. `BisaDikirim` berisi `getBeratGram()` dan dipakai `BukuCetak`. `BisaDiunduh` berisi `linkUnduh()` dan dipakai `BukuDigital` serta `BukuAudio`. Supaya `Keranjang` tahu buku mana yang dikirim dan mana yang diunduh tanpa `instanceof`, saya menambah interface `PencatatPeran`. Setiap buku mendaftarkan perannya sendiri lewat `daftarkanPeran()`. Dengan begitu `StrukPrinter` cukup memanggil `keranjang.totalBerat()` dan `keranjang.getUnduhan()`. Interface `Produk` akhirnya saya hapus karena bagian umumnya sudah ada di `Buku`.

## D (Dependency Inversion Principle)

Kode awal:

```java
class Toko {
    ArrayList<Buku> keranjang = new ArrayList<>();
    EmailSender email = new EmailSender();
    FileRiwayat riwayat = new FileRiwayat();
    ...
}
```

Di sini class yang mengurus checkout membuat sendiri `EmailSender` dan `FileRiwayat` dengan `new`, jadi dia terikat langsung ke class konkretnya. Kalau suatu saat notifikasinya mau lewat WhatsApp atau riwayatnya disimpan ke database, kode checkout harus ikut diubah. Selain itu, checkout jadi susah diuji karena tidak bisa diberi pengganti palsu yang tidak benar-benar mengirim email.

Saya membuat dua interface, `PenyimpanRiwayat` (diimplementasikan `FileRiwayat`) dan `PengirimNotifikasi` (diimplementasikan `EmailSender`). `Kasir` sekarang menerima `StrukPrinter`, `PenyimpanRiwayat`, dan `PengirimNotifikasi` dari constructor, dan tidak memanggil `new` sendiri. Semua object itu dirakit di satu tempat saja, yaitu `main` di `TokoBukuSolid`.

## Yang sengaja tidak saya buat abstraksi (YAGNI/KISS)

Ada beberapa bagian yang sengaja saya biarkan sederhana. `StrukPrinter` tetap class biasa karena sejauh ini struknya cuma satu macam, yaitu teks di layar. Tugas juga hanya mewajibkan interface untuk riwayat dan notifikasi, jadi interface printer hanya akan menambah file. `Rupiah` cukup satu method statis karena format uangnya cuma satu. Hitungan ongkir (Rp5.000 per 500 gram) saya taruh langsung di `BukuCetak`, karena yang pakai cuma buku cetak dan aturannya juga cuma satu. `Keranjang` tidak saya buatkan interface, dan saya tidak membuat factory untuk membuat buku. `Produk` saya hapus karena `Buku` sudah cukup. Kalau nanti memang ada kebutuhan baru, misalnya struk PDF atau ongkir yang beda per kurir, baru abstraksinya ditambahkan. Untuk sekarang kode yang sederhana lebih gampang dibaca.
