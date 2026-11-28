import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Tanggung jawab: menyimpan buku yang dibeli.
class Keranjang {
    private final List<Buku> daftar = new ArrayList<>();

    void tambah(Buku buku) {
        daftar.add(buku);
    }

    List<Buku> getDaftar() {
        return Collections.unmodifiableList(daftar);
    }

    int jumlah() {
        return daftar.size();
    }
}
