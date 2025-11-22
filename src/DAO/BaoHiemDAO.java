package DAO;

import JdbcHelper.JdbcHelper;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Model.QuanLyBaoHiem;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BaoHiemDAO {
    private Connection conn;

    public BaoHiemDAO(Connection conn) {
        this.conn = conn;
    }
    public void insert(QuanLyBaoHiem bh) throws SQLException {
        String sql = "INSERT INTO BaoHiem (MaBaoHiem, TenNhanSu, LoaiBaoHiem, NgayCap, NgayHetHan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bh.getMaBaoHiem());
            stmt.setString(2, bh.getTenNhanSu());
            stmt.setString(3, bh.getLoaiBaoHiem());
            stmt.setDate(4, new java.sql.Date(bh.getNgayCap().getTime()));
            stmt.setDate(5, new java.sql.Date(bh.getNgayHetHan().getTime()));
            stmt.executeUpdate();
        }
    }

    public boolean updateTheoTenNhanSu(QuanLyBaoHiem bh) throws SQLException {
        String sql = "UPDATE BaoHiem SET LoaiBaoHiem = ?, NgayCap = ?, NgayHetHan = ? WHERE TenNhanSu = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, bh.getLoaiBaoHiem());
            stmt.setDate(2, new java.sql.Date(bh.getNgayCap().getTime()));
            stmt.setDate(3, new java.sql.Date(bh.getNgayHetHan().getTime()));
            stmt.setString(4, bh.getTenNhanSu()); // điều kiện WHERE ở đây

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public void delete(int maBaoHiem) {
        String sql = "DELETE FROM BaoHiem WHERE MaBaoHiem = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, maBaoHiem);
            stmt.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(BaoHiemDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public QuanLyBaoHiem findById(int maBaoHiem) throws SQLException {
        String sql = "SELECT * FROM BaoHiem WHERE MaBaoHiem = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, maBaoHiem);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new QuanLyBaoHiem(
                    rs.getInt("MaBaoHiem"),
                    rs.getString("TenNhanSu"),
                    rs.getString("LoaiBaoHiem"),
                    rs.getDate("NgayCap"),
                    rs.getDate("NgayHetHan")
                );
            }
        }
        return null;
    }

    public List<QuanLyBaoHiem> findByTenNhanSu(String tenNhanSu) throws SQLException {
        List<QuanLyBaoHiem> list = new ArrayList<>();
        String sql = "SELECT * FROM BaoHiem WHERE TenNhanSu LIKE ?";
try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + tenNhanSu + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new QuanLyBaoHiem(
                    rs.getInt("MaBaoHiem"),
                    rs.getString("TenNhanSu"),
                    rs.getString("LoaiBaoHiem"),
                    rs.getDate("NgayCap"),
                    rs.getDate("NgayHetHan")
                ));
            }
        }
        return list;
    }

    public List<QuanLyBaoHiem> getAll() throws SQLException {
        List<QuanLyBaoHiem> list = new ArrayList<>();
        String sql = "SELECT * FROM BaoHiem";
        try (Connection conn = JdbcHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new QuanLyBaoHiem(
                    rs.getInt("MaBaoHiem"),
                    rs.getString("TenNhanSu"),
                    rs.getString("LoaiBaoHiem"),
                    rs.getDate("NgayCap"),
                    rs.getDate("NgayHetHan")
                ));
            }
        }
        return list;
    }
}