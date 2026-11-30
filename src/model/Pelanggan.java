package model;

public class Pelanggan extends User {

    private String alamat;
    private String noHp;
    private Keranjang keranjang;

    public Pelanggan(String id, String nama, String username, String password, String alamat, String noHp) {
        super(id, nama, username, password);
        if (alamat == null || alamat.trim().isEmpty()) {
            throw new IllegalArgumentException("Alamat tidak boleh kosong!");
        }
        if (noHp == null || noHp.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor HP tidak boleh kosong!");
        }
        this.alamat = alamat;
        this.noHp = noHp;
        this.keranjang = new Keranjang();
    }

    public String getAlamat() {
        return alamat;
    }

    public String getNoHp() {
        return noHp;
    }

    public Keranjang getKeranjang() {
        return keranjang;
    }

    @Override
    public String getRole() {
        return "Pelanggan";
    }
}
