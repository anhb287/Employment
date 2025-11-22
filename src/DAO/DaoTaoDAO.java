/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Model.QuanLyDaoTao;

public class DaoTaoDAO {
    private Connection conn;

    public DaoTaoDAO(Connection conn) {
        this.conn = conn;
    }

    public void insertDaoTao(QuanLyDaoTao dt) throws SQLException {
        String sql = "INSERT INTO daotao (MaDaoTao, MaNhanSu, TenKhoaHoc, NgayBatDau, NgayKetThuc) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dt.getMaDaoTao());
            ps.setInt(2, dt.getMaNhanSu());
            ps.setString(3, dt.getTenKhoaHoc());
            ps.setDate(4, new java.sql.Date(dt.getNgayBatDau().getTime()));
            ps.setDate(5, new java.sql.Date(dt.getNgayKetThuc().getTime()));
            ps.executeUpdate();
        }
    }

    public void updateDaoTao(QuanLyDaoTao dt) throws SQLException {
        String sql = "UPDATE daotao SET MaNhanSu = ?, TenKhoaHoc = ?, NgayBatDau = ?, NgayKetThuc = ? WHERE MaDaoTao = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dt.getMaNhanSu());
            ps.setString(2, dt.getTenKhoaHoc());
            ps.setDate(3, new java.sql.Date(dt.getNgayBatDau().getTime()));
            ps.setDate(4, new java.sql.Date(dt.getNgayKetThuc().getTime()));
            ps.setInt(5, dt.getMaDaoTao());
            ps.executeUpdate();
        }
    }

    public void deleteDaoTao(int maDaoTao) throws SQLException {
        String sql = "DELETE FROM daotao WHERE MaDaoTao = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDaoTao);
            ps.executeUpdate();
        }
    }

    public List<QuanLyDaoTao> getAllDaoTao() throws SQLException {
        List<QuanLyDaoTao> list = new ArrayList<>();
        String sql = "SELECT * FROM daotao";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                QuanLyDaoTao dt = new QuanLyDaoTao(
                    rs.getInt("MaDaoTao"),
                    rs.getInt("MaNhanSu"),
                    rs.getString("TenKhoaHoc"),
                    rs.getDate("NgayBatDau"),
                    rs.getDate("NgayKetThuc")
                );
                list.add(dt);
            }
        }
        return list;
    }
}
