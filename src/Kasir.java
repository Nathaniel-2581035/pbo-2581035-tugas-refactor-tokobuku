// Tanggung jawab: mengatur alur checkout (hitung, cetak, simpan, kirim).
class Kasir {
    private final AturanHarga aturanHarga = new AturanHarga();
    private final AturanBayar aturanBayar = new AturanBayar();
    private final StrukPrinter printer = new StrukPrinter();
    private final FileRiwayat riwayat = new FileRiwayat();
    private final EmailSender email = new EmailSender();

    void checkout(String pelanggan, String alamatEmail, Keranjang keranjang, String metode) {
        int total = 0;
        for (Buku b : keranjang.getDaftar()) {
            total += aturanHarga.hargaAkhir(b);
        }
        int bayar = aturanBayar.totalBayar(metode, total);

        printer.cetak(pelanggan, keranjang, metode, total, bayar);
        riwayat.simpan(pelanggan + ";" + keranjang.jumlah() + " buku;" + Rupiah.format(bayar));
        email.kirim(alamatEmail, "Terima kasih " + pelanggan + ", total bayar " + Rupiah.format(bayar));
    }
}
