class BukuDigital extends Buku {
    private final double ukuranMB;

    BukuDigital(String judul, String penulis, int harga, double ukuranMB) {
        super(judul, penulis, harga);
        this.ukuranMB = ukuranMB;
    }

    public int getBeratGram() {
        throw new UnsupportedOperationException(getJudul() + " tidak punya berat");
    }

    public String linkUnduh() {
        return "https://toko.buku/ebook/" + slug();
    }

    public int getDurasiMenit() {
        throw new UnsupportedOperationException(getJudul() + " bukan buku audio");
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
