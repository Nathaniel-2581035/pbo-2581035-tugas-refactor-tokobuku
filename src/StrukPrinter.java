// Tanggung jawab: mencetak struk ke layar.
class StrukPrinter {
    private final AturanHarga aturanHarga = new AturanHarga();
    private final AturanBayar aturanBayar = new AturanBayar();

    void cetak(String pelanggan, Keranjang keranjang, String metode, int total, int bayar) {
        System.out.println("================ STRUK =================");
        System.out.println("Pelanggan : " + pelanggan);
        for (Buku b : keranjang.getDaftar()) {
            System.out.println(b.getJudul() + " (" + b.getPenulis() + ")");
            System.out.println("  Harga       : " + Rupiah.format(b.getHarga()));
            System.out.println("  Keterangan  : " + aturanHarga.keterangan(b));
            System.out.println("  Harga akhir : " + Rupiah.format(aturanHarga.hargaAkhir(b)));
        }
        System.out.println("-----------------------------------------");
        System.out.println("Total belanja : " + Rupiah.format(total));
        System.out.println("Metode bayar  : " + aturanBayar.namaMetode(metode));
        System.out.println("Total bayar   : " + Rupiah.format(bayar));

        int totalBerat = 0;
        for (Buku b : keranjang.getDaftar()) {
            if (b.jenis.equals("CETAK")) {
                totalBerat += b.getBeratGram();
            }
        }
        System.out.println("Berat kiriman : " + totalBerat + " gram");

        System.out.println("-------------- LINK UNDUH ---------------");
        for (Buku b : keranjang.getDaftar()) {
            if (!b.jenis.equals("CETAK")) {
                System.out.println(b.linkUnduh());
            }
        }
        System.out.println("-----------------------------------------");
    }
}
