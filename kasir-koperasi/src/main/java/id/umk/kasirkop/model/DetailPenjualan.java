package id.umk.kasirkop.model;

/** Satu baris belanja. Hanya dibuat oleh Penjualan (composition). */
public class DetailPenjualan {
    private final Produk produk;
    private final double jumlah;
    private final double subtotal;

    DetailPenjualan(Produk produk, double jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk wajib dipilih");
        }
        this.produk = produk;
        this.jumlah = jumlah;
        this.subtotal = produk.hitungSubtotal(jumlah);
    }

    public Produk getProduk() {
        return produk;
    }

    public double getJumlah() {
        return jumlah;
    }

    public double getSubtotal() {
        return subtotal;
    }
}
