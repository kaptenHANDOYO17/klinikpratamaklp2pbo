package klinik.model;

import klinik.exception.ValidasiException;
import klinik.util.FormatUtil;

/**
 * Dokter klinik. Turunan dari Orang.
 * Dokter bertugas di Poli Umum atau Poli Gigi, dan bisa aktif / tidak aktif praktik.
 *
 * Dokter Poli Gigi punya KUOTA HARIAN: jumlah maksimal pasien yang bisa ditangani per hari
 * (tindakan gigi butuh waktu lama). Dokter Poli Umum tidak dibatasi kuota (disimpan 0).
 */
public class Dokter extends Orang {

    public static final int KUOTA_MIN = 1;
    public static final int KUOTA_MAKS = 50;
    public static final int KUOTA_DEFAULT = 10;

    private Poli poli;
    private String noSip;      // Surat Izin Praktik
    private boolean aktif;
    private int kuotaHarian;   // hanya berlaku untuk Poli Gigi; 0 = tanpa batas

    /** Konstruktor lama: dokter gigi otomatis mendapat kuota default. */
    public Dokter(String id, String nama, String noTelp, String alamat,
                  Poli poli, String noSip, boolean aktif) throws ValidasiException {
        this(id, nama, noTelp, alamat, poli, noSip, aktif, KUOTA_DEFAULT);
    }

    /** OVERLOADING konstruktor: sama seperti di atas, ditambah kuota harian. */
    public Dokter(String id, String nama, String noTelp, String alamat,
                  Poli poli, String noSip, boolean aktif, int kuotaHarian) throws ValidasiException {
        super(id, nama, noTelp, alamat);
        setPoli(poli);             // harus sebelum setKuotaHarian karena validasinya bergantung pada poli
        setNoSip(noSip);
        setAktif(aktif);
        setKuotaHarian(kuotaHarian);
    }

    @Override
    public String getPeran() {
        return "Dokter";
    }

    @Override
    public String tampilkanInfo() {
        return infoDasar()
                + FormatUtil.baris("Poli", poli.toString())
                + FormatUtil.baris("No. SIP", noSip)
                + FormatUtil.baris("Kuota Harian", punyaKuota() ? kuotaHarian + " pasien/hari" : "Tanpa batas")
                + FormatUtil.baris("Status", aktif ? "Aktif praktik" : "Tidak aktif");
    }

    /** Hanya dokter Poli Gigi yang dibatasi kuota harian. */
    public boolean punyaKuota() {
        return poli == Poli.GIGI;
    }

    @Override
    public String toString() {
        return getId() + " - " + getNama();
    }

    // ===== Getter & Setter dengan validasi =====

    public Poli getPoli() {
        return poli;
    }

    public void setPoli(Poli poli) throws ValidasiException {
        if (poli == null) {
            throw new ValidasiException("Pilih poli dokter.");
        }
        this.poli = poli;
    }

    public String getNoSip() {
        return noSip;
    }

    public void setNoSip(String noSip) throws ValidasiException {
        String bersih = (noSip == null) ? "" : noSip.trim();
        if (bersih.length() < 5) {
            throw new ValidasiException("No. SIP wajib diisi (minimal 5 karakter).");
        }
        if (!bersih.matches("[A-Za-z0-9./-]+")) {
            throw new ValidasiException("No. SIP hanya boleh huruf, angka, titik, garis miring, dan strip.");
        }
        this.noSip = bersih;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public int getKuotaHarian() {
        return kuotaHarian;
    }

    public void setKuotaHarian(int kuotaHarian) throws ValidasiException {
        if (!punyaKuota()) {
            this.kuotaHarian = 0;  // dokter Poli Umum tidak memakai kuota
            return;
        }
        if (kuotaHarian < KUOTA_MIN || kuotaHarian > KUOTA_MAKS) {
            throw new ValidasiException("Kuota harian dokter gigi harus " + KUOTA_MIN + " sampai "
                    + KUOTA_MAKS + " pasien per hari.");
        }
        this.kuotaHarian = kuotaHarian;
    }
}
