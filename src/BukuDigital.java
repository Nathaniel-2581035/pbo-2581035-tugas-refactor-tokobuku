class BukuDigital extends Buku {
    private final double ukuranMB;

    BukuDigital(String judul, String penulis, int harga, double ukuranMB) {
        super(judul, penulis, harga);
        this.ukuranMB = ukuranMB;
    }

    public String linkUnduh() {
        return "https://toko.buku/ebook/" + slug();
    }

    @Override
    int hargaAkhir() {
        return getHarga() * 80 / 100;
    }

    @Override
    String keterangan() {
        return ukuranMB + " MB, diskon 20%";
    }
}
