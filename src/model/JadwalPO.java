package model;

import exception.KuotaPenuhException;
import java.time.LocalDate;

public class JadwalPO {

    private String idJadwal;
    private LocalDate tanggalBuka;
    private LocalDate tanggalTutup;
    private LocalDate tanggalAmbil;
    private int kuota;
    private int kuotaTerpakai;

    public JadwalPO(String idJadwal, LocalDate tanggalBuka, LocalDate tanggalTutup, LocalDate tanggalAmbil, int kuota) {
        if (idJadwal == null || idJadwal.trim().isEmpty()) {
            throw new IllegalArgumentException("ID jadwal tidak boleh kosong!");
        }
        if (tanggalBuka == null || tanggalTutup == null || tanggalAmbil == null) {
            throw new IllegalArgumentException("Tanggal jadwal PO tidak boleh kosong!");
        }
        if (tanggalTutup.isBefore(tanggalBuka)) {
            throw new IllegalArgumentException("Tanggal tutup tidak boleh sebelum tanggal buka!");
        }
        if (tanggalAmbil.isBefore(tanggalTutup)) {
            throw new IllegalArgumentException("Tanggal ambil tidak boleh sebelum tanggal tutup!");
        }
        if (kuota <= 0) {
            throw new IllegalArgumentException("Kuota harus lebih dari 0!");
        }
        this.idJadwal = idJadwal;
        this.tanggalBuka = tanggalBuka;
        this.tanggalTutup = tanggalTutup;
        this.tanggalAmbil = tanggalAmbil;
        this.kuota = kuota;
        this.kuotaTerpakai = 0;
    }

    public String getIdJadwal() {
        return idJadwal;
    }

    public LocalDate getTanggalBuka() {
        return tanggalBuka;
    }

    public LocalDate getTanggalTutup() {
        return tanggalTutup;
    }

    public LocalDate getTanggalAmbil() {
        return tanggalAmbil;
    }

    public int getKuota() {
        return kuota;
    }

    public int getKuotaTerpakai() {
        return kuotaTerpakai;
    }

    public boolean isBuka(LocalDate tanggal) {
        if (tanggal == null) {
            return false;
        }
        return !tanggal.isBefore(tanggalBuka) && !tanggal.isAfter(tanggalTutup);
    }

    public int sisaKuota() {
        return kuota - kuotaTerpakai;
    }

    public void pakaiKuota(int jumlah) throws KuotaPenuhException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah kuota harus lebih dari 0!");
        }
        if (jumlah > sisaKuota()) {
            throw new KuotaPenuhException("Kuota jadwal PO tidak cukup! Sisa: " + sisaKuota());
        }
        this.kuotaTerpakai = this.kuotaTerpakai + jumlah;
    }

    public void updateJadwal(LocalDate tanggalBuka, LocalDate tanggalTutup, LocalDate tanggalAmbil, int kuota) {
        if (tanggalBuka == null || tanggalTutup == null || tanggalAmbil == null) {
            throw new IllegalArgumentException("Tanggal jadwal PO tidak boleh kosong!");
        }
        if (tanggalTutup.isBefore(tanggalBuka)) {
            throw new IllegalArgumentException("Tanggal tutup tidak boleh sebelum tanggal buka!");
        }
        if (tanggalAmbil.isBefore(tanggalTutup)) {
            throw new IllegalArgumentException("Tanggal ambil tidak boleh sebelum tanggal tutup!");
        }
        if (kuota <= 0) {
            throw new IllegalArgumentException("Kuota harus lebih dari 0!");
        }
        if (kuota < this.kuotaTerpakai) {
            throw new IllegalArgumentException("Kuota tidak boleh kurang dari kuota yang sudah terpakai (" + this.kuotaTerpakai + ")!");
        }
        this.tanggalBuka = tanggalBuka;
        this.tanggalTutup = tanggalTutup;
        this.tanggalAmbil = tanggalAmbil;
        this.kuota = kuota;
    }
}
