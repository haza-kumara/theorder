package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Toko{

    private String idToko;
    private String namaToko;
    private String alamatToko;
    private String deskripsi;
    private Penjual penjual;
    private List<Menu> daftarMenu;
    private List<JadwalPO> daftarJadwal;

    public Toko(String idToko, String namaToko, String alamatToko, String deskripsi, Penjual penjual) {
        if (idToko == null || idToko.trim().isEmpty()) {
            throw new IllegalArgumentException("ID toko tidak boleh kosong!");
        }
        if (namaToko == null || namaToko.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama toko tidak boleh kosong!");
        }
        if (alamatToko == null || alamatToko.trim().isEmpty()) {
            throw new IllegalArgumentException("Alamat toko tidak boleh kosong!");
        }
        if (penjual == null) {
            throw new IllegalArgumentException("Penjual tidak boleh kosong!");
        }
        this.idToko = idToko;
        this.namaToko = namaToko;
        this.alamatToko = alamatToko;
        if (deskripsi == null) {
            this.deskripsi = "";
        } else {
            this.deskripsi = deskripsi;
        }
        this.penjual = penjual;
        this.daftarMenu = new ArrayList<Menu>();
        this.daftarJadwal = new ArrayList<JadwalPO>();
    }

    public String getIdToko() {
        return idToko;
    }

    public String getNamaToko() {
        return namaToko;
    }

    public String getAlamatToko() {
        return alamatToko;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public Penjual getPenjual() {
        return penjual;
    }

    public List<Menu> getDaftarMenu() {
        return new ArrayList<Menu>(daftarMenu);
    }

    public List<JadwalPO> getDaftarJadwal() {
        return new ArrayList<JadwalPO>(daftarJadwal);
    }

    public void tambahMenu(Menu menu) {
        if (menu == null) {
            throw new IllegalArgumentException("Menu tidak boleh kosong!");
        }
        daftarMenu.add(menu);
    }

    public void hapusMenu(String idMenu) {
        if (idMenu == null || idMenu.trim().isEmpty()) {
            return;
        }
        for (int i = 0; i < daftarMenu.size(); i++) {
            if (daftarMenu.get(i).getIdMenu().equals(idMenu)) {
                daftarMenu.remove(i);
                break;
            }
        }
    }

    public Menu cariMenu(String idMenu) {
        if (idMenu == null || idMenu.trim().isEmpty()) {
            return null;
        }
        for (Menu menu : daftarMenu) {
            if (menu.getIdMenu().equals(idMenu)) {
                return menu;
            }
        }
        return null;
    }

    public void tambahJadwal(JadwalPO jadwal) {
        if (jadwal == null) {
            throw new IllegalArgumentException("Jadwal PO tidak boleh kosong!");
        }
        daftarJadwal.add(jadwal);
    }

    public JadwalPO cariJadwal(String idJadwal) {
        if (idJadwal == null || idJadwal.trim().isEmpty()) {
            return null;
        }
        for (JadwalPO jadwal : daftarJadwal) {
            if (jadwal.getIdJadwal().equals(idJadwal)) {
                return jadwal;
            }
        }
        return null;
    }

    public void hapusJadwal(String idJadwal) {
        if (idJadwal == null || idJadwal.trim().isEmpty()) {
            return;
        }
        for (int i = 0; i < daftarJadwal.size(); i++) {
            if (daftarJadwal.get(i).getIdJadwal().equals(idJadwal)) {
                daftarJadwal.remove(i);
                break;
            }
        }
    }

    public List<JadwalPO> getJadwalAktif(LocalDate tanggal) {
        List<JadwalPO> hasil = new ArrayList<JadwalPO>();
        if (tanggal == null) {
            return hasil;
        }
        for (JadwalPO jadwal : daftarJadwal) {
            if (jadwal.isBuka(tanggal)) {
                hasil.add(jadwal);
            }
        }
        return hasil;
    }
}
