class BukuCetak extends Buku implements BisaDikirim {
    private final int beratGram;

    BukuCetak(String judul, String penulis, int harga, int beratGram) {
        super(judul, penulis, harga);
        this.beratGram = beratGram;
    }

    @Override
    public int getBeratGram() {
        return beratGram;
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

    @Override
    void daftarkanPeran(PencatatPeran pencatat) {
        pencatat.catatDikirim(this);
    }
}
