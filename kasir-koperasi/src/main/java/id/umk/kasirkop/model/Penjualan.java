package id.umk.kasirkop.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Header transaksi penjualan beserta daftar barangnya. */
public class Penjualan {
    private String no;
    private LocalDate tanggal;
    private Pelanggan pelanggan;
    private Petugas petugas;
    private String status = "BARU";
    private final List<DetailPenjualan> daftarDetail = new ArrayList<>();

    public Penjualan() {
        this.tanggal = LocalDate.now();
    }

    public Penjualan(String no, LocalDate tanggal, Pelanggan pelanggan, Petugas petugas) {
        setNo(no);
        setTanggal(tanggal);
        setPelanggan(pelanggan);
        setPetugas(petugas);
    }

    /** Overloading: tanpa jumlah berarti beli 1. */
    public void tambahDetail(Produk produk) {
        tambahDetail(produk, 1);
    }

    /** Overloading: jumlah ditentukan. */
    public void tambahDetail(Produk produk, double jumlah) {
        daftarDetail.add(new DetailPenjualan(produk, jumlah));
    }

    public double getTotalBelanja() {
        double total = 0;
        for (DetailPenjualan detail : daftarDetail) {
            total += detail.getSubtotal();
        }
        return total;
    }

    public double getPotongan() {
        return getTotalBelanja() * pelanggan.getPersenDiskon() / 100;
    }

    public double getTotalBayar() {
        return getTotalBelanja() - getPotongan();
    }

    public List<DetailPenjualan> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        if (no == null || no.isBlank()) {
            throw new IllegalArgumentException("Nomor transaksi tidak boleh kosong");
        }
        this.no = no.trim();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal wajib diisi");
        }
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih");
        }
        this.pelanggan = pelanggan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas wajib diisi");
        }
        this.petugas = petugas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status tidak boleh kosong");
        }
        this.status = status;
    }
}
