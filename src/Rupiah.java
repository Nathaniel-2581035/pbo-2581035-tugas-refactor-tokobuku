// Satu-satunya tempat aturan format uang (Rp120.000).
class Rupiah {
    private Rupiah() {
    }

    static String format(int angka) {
        return String.format("Rp%,d", angka).replace(',', '.');
    }
}
