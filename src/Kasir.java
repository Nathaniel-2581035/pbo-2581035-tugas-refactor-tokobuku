// Tanggung jawab: mengatur alur checkout (hitung, cetak, simpan, kirim).
class Kasir {
    private final StrukPrinter printer = new StrukPrinter();
    private final FileRiwayat riwayat = new FileRiwayat();
    private final EmailSender email = new EmailSender();

    void checkout(String pelanggan, String alamatEmail, Keranjang keranjang, MetodeBayar metode) {
        int bayar = metode.totalBayar(keranjang.totalBelanja());

        printer.cetak(pelanggan, keranjang, metode, bayar);
        riwayat.simpan(pelanggan + ";" + keranjang.jumlah() + " buku;" + Rupiah.format(bayar));
        email.kirim(alamatEmail, "Terima kasih " + pelanggan + ", total bayar " + Rupiah.format(bayar));
    }
}
