import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Tanggung jawab: menyimpan buku yang dibeli dan menjumlahkan harga & beratnya.
class Keranjang implements PencatatPeran {
    private final List<Buku> daftar = new ArrayList<>();
    private final List<BisaDikirim> kiriman = new ArrayList<>();
    private final List<BisaDiunduh> unduhan = new ArrayList<>();

    void tambah(Buku buku) {
        daftar.add(buku);
        buku.daftarkanPeran(this);
    }

    @Override
    public void catatDikirim(BisaDikirim buku) {
        kiriman.add(buku);
    }

    @Override
    public void catatDiunduh(BisaDiunduh buku) {
        unduhan.add(buku);
    }

    List<Buku> getDaftar() {
        return Collections.unmodifiableList(daftar);
    }

    List<BisaDiunduh> getUnduhan() {
        return Collections.unmodifiableList(unduhan);
    }

    int jumlah() {
        return daftar.size();
    }

    int totalBelanja() {
        int total = 0;
        for (Buku b : daftar) {
            total += b.hargaAkhir();
        }
        return total;
    }

    int totalBerat() {
        int total = 0;
        for (BisaDikirim b : kiriman) {
            total += b.getBeratGram();
        }
        return total;
    }
}
