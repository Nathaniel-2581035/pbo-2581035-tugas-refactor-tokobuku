// Tanggung jawab: mengatur alur checkout (hitung, cetak, simpan, kirim).
// Semua ketergantungan diterima lewat constructor; Kasir tidak memanggil new.
class Kasir {
    private final StrukPrinter printer;
    private final PenyimpanRiwayat riwayat;
    private final PengirimNotifikasi notifikasi;

    Kasir(StrukPrinter printer, PenyimpanRiwayat riwayat, PengirimNotifikasi notifikasi) {
        this.printer = printer;
        this.riwayat = riwayat;
        this.notifikasi = notifikasi;
    }

    void checkout(String pelanggan, String alamatEmail, Keranjang keranjang, MetodeBayar metode) {
        int bayar = metode.totalBayar(keranjang.totalBelanja());

        printer.cetak(pelanggan, keranjang, metode, bayar);
        riwayat.simpan(pelanggan + ";" + keranjang.jumlah() + " buku;" + Rupiah.format(bayar));
        notifikasi.kirim(alamatEmail, "Terima kasih " + pelanggan + ", total bayar " + Rupiah.format(bayar));
    }
}
