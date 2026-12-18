package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11. Aturan sama dengan JdbcAsetDAO. Aset dimuat lewat AsetDAO yang diberikan,
 * peminjam dari tabel peminjam (join atau query terpisah, keputusan Anda).
 *
 * <p>Peminjam dimuat dengan JOIN pada query yang sama, sedangkan aset dimuat lewat {@link AsetDAO}
 * agar pembuatan objek aset tetap lewat AsetFactory. DAO ini tidak memvalidasi perpindahan status;
 * aturan itu milik {@code Peminjaman.ubahStatus} di lapisan bisnis.
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        if (peminjaman == null) {
            throw new IllegalArgumentException("peminjaman tidak boleh null");
        }
        String sql = "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setObject(4, peminjaman.getMulai());
            ps.setObject(5, peminjaman.getSelesai());
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        if (id == null) {
            throw new IllegalArgumentException("id tidak boleh null");
        }
        String sql = "SELECT p.id, p.peminjam_id, pm.nama AS nama_peminjam, p.aset_kode,"
                + " p.mulai, p.selesai, p.status"
                + " FROM peminjaman p JOIN peminjam pm ON pm.id = p.peminjam_id"
                + " WHERE p.id = ?";
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Peminjam peminjam = new Peminjam(rs.getString("peminjam_id"), rs.getString("nama_peminjam"));
                String kodeAset = rs.getString("aset_kode");
                Aset aset = asetDao.cariByKode(kodeAset)
                        .orElseThrow(() -> new DataAksesException("Aset tidak ditemukan: " + kodeAset, null));
                Peminjaman hasil = new Peminjaman(
                        rs.getString("id"),
                        peminjam,
                        aset,
                        rs.getObject("mulai", LocalDateTime.class),
                        rs.getObject("selesai", LocalDateTime.class));
                hasil.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
                return Optional.of(hasil);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        if (id == null || status == null) {
            throw new IllegalArgumentException("id dan status tidak boleh null");
        }
        String sql = "UPDATE peminjaman SET status = ? WHERE id = ?";
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }
}