class BukuCetak extends Buku {
    private final int beratGram;

    BukuCetak(String judul, String penulis, int harga, int beratGram) {
        super(judul, penulis, harga);
        this.beratGram = beratGram;
    }

    public int getBeratGram() {
        return beratGram;
    }

    public String linkUnduh() {
        throw new UnsupportedOperationException(getJudul() + " tidak bisa diunduh");
    }

    public int getDurasiMenit() {
        throw new UnsupportedOperationException(getJudul() + " bukan buku audio");
    }

    int hitungOngkir() {
        int kelipatan = (beratGram + 499) / 500;
        return kelipatan * 5000;
    }

    @Override
    int hargaAkhir() {
        return getHarga() + hitungOngkir();
    }

    @Override
    String keterangan() {
        return beratGram + " gram, ongkir " + Rupiah.format(hitungOngkir());
    }
}
