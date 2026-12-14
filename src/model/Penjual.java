package model;

public class Penjual extends User {

    private Toko toko;

    public Penjual(String id, String nama, String username, String password) {
        super(id, nama, username, password);
        this.toko = null;
    }

    public void setToko(Toko toko) {
        if (toko == null) {
            throw new IllegalArgumentException("Toko tidak boleh kosong!");
        }
        this.toko = toko;
    }

    public Toko getToko() {
        return toko;
    }

    @Override
    public String getRole() {
        return "Penjual";
    }
}
