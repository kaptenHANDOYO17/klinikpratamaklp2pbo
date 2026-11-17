package klinik.dao;

import klinik.exception.DataException;
import klinik.exception.ValidasiException;
import klinik.model.Dokter;
import klinik.model.Poli;

/**
 * Menyimpan data dokter di file data/dokter.txt. ID: DR001, DR002, ...
 * Kolom ke-8 = kuota harian. File lama (7 kolom, sebelum ada fitur kuota) tetap bisa dibaca:
 * dokter gigi dari file lama otomatis memakai kuota default.
 */
public class DokterDao extends FileDao<Dokter> {

    public DokterDao(String folderData) throws DataException {
        super(folderData, "dokter.txt", "DR");
        muat();
    }

    @Override
    protected String[] keKolom(Dokter d) {
        return new String[] {
            d.getId(), d.getNama(), d.getNoTelp(), d.getAlamat(),
            d.getPoli().name(), d.getNoSip(), String.valueOf(d.isAktif()),
            String.valueOf(d.getKuotaHarian())
        };
    }

    @Override
    protected Dokter dariKolom(String[] k) throws ValidasiException {
        int kuota = (k.length > 7) ? Integer.parseInt(k[7]) : Dokter.KUOTA_DEFAULT;
        return new Dokter(k[0], k[1], k[2], k[3], Poli.valueOf(k[4]), k[5], Boolean.parseBoolean(k[6]), kuota);
    }
}
