// Tanggung jawab: mencetak struk ke layar.
class StrukPrinter {
    void cetak(String pelanggan, Keranjang keranjang, MetodeBayar metode, int bayar) {
        System.out.println("================ STRUK =================");
        System.out.println("Pelanggan : " + pelanggan);
        for (Buku b : keranjang.getDaftar()) {
            System.out.println(b.getJudul() + " (" + b.getPenulis() + ")");
            System.out.println("  Harga       : " + Rupiah.format(b.getHarga()));
            System.out.println("  Keterangan  : " + b.keterangan());
            System.out.println("  Harga akhir : " + Rupiah.format(b.hargaAkhir()));
        }
        System.out.println("-----------------------------------------");
        System.out.println("Total belanja : " + Rupiah.format(keranjang.totalBelanja()));
        System.out.println("Metode bayar  : " + metode.nama());
        System.out.println("Total bayar   : " + Rupiah.format(bayar));

        System.out.println("Berat kiriman : " + keranjang.totalBerat() + " gram");

        System.out.println("-------------- LINK UNDUH ---------------");
        for (BisaDiunduh b : keranjang.getUnduhan()) {
            System.out.println(b.linkUnduh());
        }
        System.out.println("-----------------------------------------");
    }
}
