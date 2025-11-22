/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Model.QuanLyTaiKhoan;

public class TaiKhoanDAO {
    private Connection conn;

    public TaiKhoanDAO(Connection conn) {
        this.conn = conn;
    }

    public void insertTaiKhoan(QuanLyTaiKhoan tk) throws SQLException {
        String sql = "INSERT INTO taikhoan (MaTaiKhoan, TenDangNhap, MatKhau, VaiTro) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tk.getMaTaiKhoan());
            ps.setString(2, tk.getTenDangNhap());
            ps.setString(3, tk.getMatKhau());
            ps.setString(4, tk.getVaiTro());
            ps.executeUpdate();
        }
    }

    public void updateTaiKhoan(QuanLyTaiKhoan tk) throws SQLException {
        String sql = "UPDATE taikhoan SET TenDangNhap = ?, MatKhau = ?, VaiTro = ? WHERE MaTaiKhoan = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getTenDangNhap());
            ps.setString(2, tk.getMatKhau());
            ps.setString(3, tk.getVaiTro());
            ps.setInt(4, tk.getMaTaiKhoan());
            ps.executeUpdate();
        }
    }

    public void deleteTaiKhoan(int maTaiKhoan) throws SQLException {
        String sql = "DELETE FROM taikhoan WHERE MaTaiKhoan = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTaiKhoan);
            ps.executeUpdate();
        }
    }

    public List<QuanLyTaiKhoan> getAllTaiKhoan() throws SQLException {
        List<QuanLyTaiKhoan> list = new ArrayList<>();
        String sql = "SELECT * FROM taikhoan";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                QuanLyTaiKhoan tk = new QuanLyTaiKhoan(
                    rs.getInt("MaTaiKhoan"),
                    rs.getString("TenDangNhap"),
                    rs.getString("MatKhau"),
                    rs.getString("VaiTro")
                );
                list.add(tk);
            }
        }
        return list;
    }
}
