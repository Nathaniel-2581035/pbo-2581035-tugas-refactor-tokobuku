class BukuAudio extends Buku {
    private final int durasiMenit;

    BukuAudio(String judul, String penulis, int harga, int durasiMenit) {
        super(judul, penulis, harga);
        this.durasiMenit = durasiMenit;
    }

    public String linkUnduh() {
        return "https://toko.buku/audio/" + slug();
    }

    @Override
    int hargaAkhir() {
        return getHarga() * 90 / 100;
    }

    @Override
    String keterangan() {
        return durasiMenit + " menit, diskon 10%";
    }
}
