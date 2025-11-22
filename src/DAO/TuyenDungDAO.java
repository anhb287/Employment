/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Model.QuanLyTuyenDung;

public class TuyenDungDAO {
    private Connection conn;

    public TuyenDungDAO(Connection conn) {
        this.conn = conn;
    }

    public void insertTuyenDung(QuanLyTuyenDung td) throws SQLException {
        String sql = "INSERT INTO tuyendung (ViTri, TenUngVien, SoDienThoai, Email, TrangThai) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, td.getViTri());
            ps.setString(2, td.getTenUngVien());
            ps.setString(3, td.getSoDienThoai());
            ps.setString(4, td.getEmail());
            ps.setString(5, td.getTrangThai()); // ENUM lưu dưới dạng String
            ps.executeUpdate();
        }
    }

    public void updateTuyenDung(QuanLyTuyenDung td) throws SQLException {
        String sql = "UPDATE tuyendung SET ViTri = ?, TenUngVien = ?, SoDienThoai = ?, Email = ?, TrangThai = ? WHERE MaTuyenDung = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, td.getViTri());
            ps.setString(2, td.getTenUngVien());
            ps.setString(3, td.getSoDienThoai());
            ps.setString(4, td.getEmail());
            ps.setString(5, td.getTrangThai()); // ENUM
            ps.setInt(6, td.getMaTuyenDung());
            ps.executeUpdate();
        }
    }

    public void deleteTuyenDung(int maTuyenDung) throws SQLException {
        String sql = "DELETE FROM tuyendung WHERE MaTuyenDung = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTuyenDung);
            ps.executeUpdate();
        }
    }

    public List<QuanLyTuyenDung> getAllTuyenDung() throws SQLException {
        List<QuanLyTuyenDung> list = new ArrayList<>();
        String sql = "SELECT * FROM tuyendung";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                QuanLyTuyenDung td = new QuanLyTuyenDung(
                    rs.getInt("MaTuyenDung"),
                    rs.getString("ViTri"),
                    rs.getString("TenUngVien"),
                    rs.getString("SoDienThoai"),
                    rs.getString("Email"),
                    rs.getString("TrangThai") // Lấy ENUM dưới dạng String
                );
                list.add(td);
            }
        }
        return list;
    }
}
