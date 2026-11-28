// Abstraksi cara memberi tahu pelanggan (email, SMS, WhatsApp, dll.).
interface PengirimNotifikasi {
    void kirim(String alamat, String isi);
}
