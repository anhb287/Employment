package DAO;

import Model.QuanLyLuong;
import Model.QuanLyTongKetThang;
import JdbcHelper.JdbcHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LuongDAO {

    private final Connection conn;

    // Constructor nhận Connection từ JdbcHelper
    public LuongDAO() throws SQLException {
        this.conn = JdbcHelper.getConnection();
        if (this.conn == null) {
            throw new SQLException("Database connection is null. Please check your database connection.");
        }
    }

    // Lấy tổng kết tháng
    public List<QuanLyTongKetThang> getTongKetThang(int thang, int nam) throws SQLException {
        List<QuanLyTongKetThang> list = new ArrayList<>();
        String sql = "SELECT ns.TenNhanSu, c.MaNhanSu, MAX(MONTH(c.Ngay)) AS Thang, COUNT(DISTINCT c.Ngay) AS SoNgayLam, "
                + "SUM(c.TangCa) AS TongGioTangCa, c.HeSoLuong, c.LuongCoBan, c.LuongTangCa, c.LuongNgayLe, "
                + "(COUNT(DISTINCT c.Ngay) * c.LuongCoBan + SUM(c.TangCa) * c.LuongTangCa + c.LuongNgayLe) AS TongLuong "
                + "FROM chamcong c "
                + "JOIN nhansu ns ON c.MaNhanSu = ns.MaNhanSu "
                + "WHERE MONTH(c.Ngay) = ? AND YEAR(c.Ngay) = ? "
                + "GROUP BY c.MaNhanSu";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    QuanLyTongKetThang tk;
                    tk = new QuanLyTongKetThang(
                            rs.getString("MaNhanSu"),
                            rs.getString("TenNhanSu"), // Lấy tên nhân sự từ SQL
                            rs.getDate("Thang"), // Chuyển đổi `Thang`
                            rs.getInt("SoNgayLam"),
                            rs.getFloat("TongGioTangCa"),
                            rs.getFloat("HeSoLuong"),
                            rs.getFloat("LuongCoBan"),
                            rs.getFloat("LuongTangCa"),
                            rs.getFloat("LuongNgayLe"),
                            rs.getFloat("TongLuong")
                    );
                    list.add(tk);
                }
            }
        }
        return list;
    }

    // Lưu lương vào bảng lương
    public void insertLuong(QuanLyLuong luong) throws SQLException {
        String sql = "INSERT INTO luong (MaNhanSu, Thang, SoNgayLam, TongGioTangCa, HeSoLuong, TongLuong) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, luong.getMaNhanSu());
            ps.setInt(2, luong.getThang());
            ps.setInt(3, luong.getSoNgayLam());
            ps.setFloat(4, luong.getTongGioTangCa());
            ps.setFloat(5, luong.getHeSoLuong());
            ps.setFloat(6, luong.getTongLuong());
            ps.executeUpdate();
        }
    }

    // Lấy danh sách lương của nhân viên
    public List<QuanLyLuong> getAllLuong(int thang, int nam) throws SQLException {
        List<QuanLyLuong> list = new ArrayList<>();
        String sql = "SELECT l.MaNhanSu, ns.TenNhanSu, l.Thang, l.SoNgayLam, l.TongGioTangCa, l.HeSoLuong, l.TongLuong "
                + "FROM luong l "
                + "JOIN nhansu ns ON l.MaNhanSu = ns.MaNhanSu "
                + "WHERE l.Thang = ? AND YEAR(l.Thang) = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    QuanLyLuong luong = new QuanLyLuong(
                            rs.getString("MaNhanSu"),
                            rs.getString("TenNhanSu"),
                            rs.getInt("Thang"),
                            rs.getInt("SoNgayLam"),
                            rs.getFloat("TongGioTangCa"),
                            rs.getFloat("HeSoLuong"),
                            rs.getFloat("TongLuong")
                    );
                    list.add(luong);
                }
            }
        }
        return list;
    }
}
