package model;

import java.util.ArrayList;
import java.util.List;

public class Keranjang {

    private List<ItemPesanan> daftarItem;

    public Keranjang() {
        this.daftarItem = new ArrayList<ItemPesanan>();
    }

    public void tambahItem(Menu menu, int jumlah) {
        if (menu == null) {
            throw new IllegalArgumentException("Menu tidak boleh kosong!");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pesanan harus lebih dari 0!");
        }
        for (ItemPesanan item : daftarItem) {
            if (item.getMenu().getIdMenu().equals(menu.getIdMenu())) {
                item.setJumlah(item.getJumlah() + jumlah);
                return;
            }
        }
        daftarItem.add(new ItemPesanan(menu, jumlah));
    }

    public void hapusItem(String idMenu) {
        if (idMenu == null || idMenu.trim().isEmpty()) {
            return;
        }
        for (int i = 0; i < daftarItem.size(); i++) {
            if (daftarItem.get(i).getMenu().getIdMenu().equals(idMenu)) {
                daftarItem.remove(i);
                break;
            }
        }
    }

    public double hitungTotal() {
        double total = 0;
        for (ItemPesanan item : daftarItem) {
            total = total + item.hitungSubtotal();
        }
        return total;
    }

    public void kosongkan() {
        daftarItem.clear();
    }

    public boolean isKosong() {
        return daftarItem.isEmpty();
    }

    public List<ItemPesanan> getDaftarItem() {
        return new ArrayList<ItemPesanan>(daftarItem);
    }
}
