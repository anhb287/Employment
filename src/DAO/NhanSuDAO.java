package DAO;

import java.sql.*;
import Model.QuanLyNhanSu;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class NhanSuDAO {
    private Connection conn;

    public NhanSuDAO(Connection conn) {
        this.conn = conn;
    }

    // Thêm nhân sự
    public void insertNhanSu(QuanLyNhanSu ns) throws SQLException {
        String sql = "INSERT INTO nhansu (MaNhanSu, HoTen, NgaySinh, GioiTinh, SoDienThoai, Email, DiaChi, MaPhongBan, LuongCoBan) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ns.getMaNhanSu()); // sửa từ int sang String
            ps.setString(2, ns.getHoTen());
            ps.setDate(3, new java.sql.Date(ns.getNgaySinh().getTime()));
            ps.setString(4, ns.getGioiTinh());
            ps.setString(5, ns.getSoDienThoai());
            ps.setString(6, ns.getEmail());
            ps.setString(7, ns.getDiaChi());
            ps.setInt(8, ns.getMaPhongBan());
            ps.setBigDecimal(9, BigDecimal.valueOf(ns.getLuongCoBan()));
            ps.executeUpdate();
        }
    }

    // Cập nhật thông tin nhân sự
    public void updateNhanSu(QuanLyNhanSu ns) throws SQLException {
        String sql = "UPDATE nhansu SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, SoDienThoai = ?, Email = ?, DiaChi = ?, MaPhongBan = ?, LuongCoBan = ? " +
                     "WHERE MaNhanSu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ns.getHoTen());
            ps.setDate(2, new java.sql.Date(ns.getNgaySinh().getTime()));
            ps.setString(3, ns.getGioiTinh());
            ps.setString(4, ns.getSoDienThoai());
            ps.setString(5, ns.getEmail());
            ps.setString(6, ns.getDiaChi());
            ps.setInt(7, ns.getMaPhongBan());
            ps.setBigDecimal(8, BigDecimal.valueOf(ns.getLuongCoBan()));
            ps.setString(9, ns.getMaNhanSu()); // sửa từ int sang String
            ps.executeUpdate();
        }
    }

    // Xóa nhân sự theo mã
    public void deleteNhanSu(String maNhanSu) throws SQLException {
    String sql = "DELETE FROM nhansu WHERE MaNhanSu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanSu);
            ps.executeUpdate();
        }
    }

    // Lấy danh sách toàn bộ nhân sự
    public List<QuanLyNhanSu> getAllNhanSu() throws SQLException {
        List<QuanLyNhanSu> list = new ArrayList<>();
        String sql = "SELECT * FROM nhansu";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                QuanLyNhanSu ns = new QuanLyNhanSu(
                    rs.getString("MaNhanSu"), // sửa từ getInt sang getString
                    rs.getString("HoTen"),
                    rs.getDate("NgaySinh"),
                    rs.getString("GioiTinh"),
                    rs.getString("SoDienThoai"),
                    rs.getString("Email"),
                    rs.getString("DiaChi"),
                    rs.getInt("MaPhongBan"),
                    rs.getBigDecimal("LuongCoBan").doubleValue()
                );
                list.add(ns);
            }
        }
        return list;
    }
}
