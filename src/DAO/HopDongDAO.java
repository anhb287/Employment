/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Model.QuanLyHopDong;

public class HopDongDAO {
    private Connection conn;

    public HopDongDAO(Connection conn) {
        this.conn = conn;
    }

    public void insertHopDong(QuanLyHopDong hd) throws SQLException {
        if (hd == null || hd.getLoaiHopDong().isEmpty()) {
            throw new IllegalArgumentException("Dữ liệu hợp đồng không hợp lệ.");
        }
        String sql = "INSERT INTO hopdong (MaHopDong, MaNhanSu, LoaiHopDong, NgayBatDau, NgayKetThuc) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hd.getMaHopDong());
            ps.setInt(2, hd.getMaNhanSu());
            ps.setString(3, hd.getLoaiHopDong());
            ps.setDate(4, new java.sql.Date(hd.getNgayBatDau().getTime()));
            ps.setDate(5, new java.sql.Date(hd.getNgayKetThuc().getTime()));
            ps.executeUpdate();
        }
    }

    public void updateHopDong(QuanLyHopDong hd) throws SQLException {
        if (hd == null || hd.getLoaiHopDong().isEmpty()) {
            throw new IllegalArgumentException("Dữ liệu hợp đồng không hợp lệ.");
        }
        String sql = "UPDATE hopdong SET MaNhanSu = ?, LoaiHopDong = ?, NgayBatDau = ?, NgayKetThuc = ? WHERE MaHopDong = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hd.getMaNhanSu());
            ps.setString(2, hd.getLoaiHopDong());
            ps.setDate(3, new java.sql.Date(hd.getNgayBatDau().getTime()));
            ps.setDate(4, new java.sql.Date(hd.getNgayKetThuc().getTime()));
            ps.setInt(5, hd.getMaHopDong());
            ps.executeUpdate();
        }
    }

    public void deleteHopDong(int maHopDong) throws SQLException {
        String sql = "DELETE FROM hopdong WHERE MaHopDong = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHopDong);
            ps.executeUpdate();
        }
    }

    public List<QuanLyHopDong> getAllHopDong() throws SQLException {
        List<QuanLyHopDong> list = new ArrayList<>();
        String sql = "SELECT * FROM hopdong";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                QuanLyHopDong hd = new QuanLyHopDong(
                    rs.getInt("MaHopDong"),
                    rs.getInt("MaNhanSu"),
                    rs.getString("LoaiHopDong"),
                    rs.getDate("NgayBatDau"),
                    rs.getDate("NgayKetThuc")
                );
                list.add(hd);
            }
        }
        return list;
    }
}
