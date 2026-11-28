// Tempat sebuah buku mendaftarkan perannya sendiri (dikirim / diunduh),
// sehingga pemanggil tidak perlu memeriksa tipe buku dengan instanceof.
interface PencatatPeran {
    void catatDikirim(BisaDikirim buku);

    void catatDiunduh(BisaDiunduh buku);
}
