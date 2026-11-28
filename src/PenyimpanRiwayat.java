// Abstraksi tempat menyimpan riwayat transaksi (file, database, dll.).
interface PenyimpanRiwayat {
    void simpan(String baris);
}
