package model;

public class ItemPesanan {

    private Menu menu;
    private int jumlah;

    public ItemPesanan(Menu menu, int jumlah) {
        if (menu == null) {
            throw new IllegalArgumentException("Menu tidak boleh kosong!");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pesanan harus lebih dari 0!");
        }
        this.menu = menu;
        this.jumlah = jumlah;
    }

    public Menu getMenu() {
        return menu;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pesanan harus lebih dari 0!");
        }
        this.jumlah = jumlah;
    }

    public double hitungSubtotal() {
        return menu.hitungHarga(jumlah);
    }
}
