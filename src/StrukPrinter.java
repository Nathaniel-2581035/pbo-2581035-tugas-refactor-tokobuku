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

        int totalBerat = 0;
        for (Buku b : keranjang.getDaftar()) {
            if (b instanceof BukuCetak) {
                totalBerat += ((BukuCetak) b).getBeratGram();
            }
        }
        System.out.println("Berat kiriman : " + totalBerat + " gram");

        System.out.println("-------------- LINK UNDUH ---------------");
        for (Buku b : keranjang.getDaftar()) {
            if (b instanceof BukuDigital) {
                System.out.println(((BukuDigital) b).linkUnduh());
            } else if (b instanceof BukuAudio) {
                System.out.println(((BukuAudio) b).linkUnduh());
            }
        }
        System.out.println("-----------------------------------------");
    }
}
