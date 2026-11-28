// Dasar semua buku. Tiap jenis buku menentukan sendiri harga akhir dan
// keterangannya, jadi tidak perlu lagi field "jenis" dan switch.
abstract class Buku {
    private final String judul;
    private final String penulis;
    private final int harga;

    Buku(String judul, String penulis, int harga) {
        this.judul = judul;
        this.penulis = penulis;
        this.harga = harga;
    }

    public String getJudul() {
        return judul;
    }

    public String getPenulis() {
        return penulis;
    }

    public int getHarga() {
        return harga;
    }

    protected String slug() {
        return judul.toLowerCase().replace(' ', '-');
    }

    abstract int hargaAkhir();

    abstract String keterangan();

    // Buku memberi tahu perannya sendiri: dikirim, diunduh, atau keduanya.
    abstract void daftarkanPeran(PencatatPeran pencatat);
}
