package DAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import JdbcHelper.JdbcHelper; // Kết nối CSDL
import Model.QuanLyPhongBan; // Đúng đường dẫn của class QuanLyPhongBan

public class PhongBanDAO {
    public PhongBanDAO() {
    }

    public void insertPhongBan(QuanLyPhongBan pb) throws SQLException {
        String sql = "INSERT INTO phongban (TenPhongBan) VALUES (?)";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, pb.getTenPhongBan()); // ✅ Sửa lỗi thiếu `()`
            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Không thể chèn dữ liệu!");
            }

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    pb.setMaPhongBan(rs.getInt(1)); // ✅ Sửa lỗi cập nhật ID mới
                    System.out.println("ID phòng ban mới: " + pb.getMaPhongBan());
                } else {
                    throw new SQLException("Không lấy được ID sau khi insert!");
                }
            }
        }
    }

    public void updatePhongBan(QuanLyPhongBan pb) throws SQLException {
        String sql = "UPDATE phongban SET TenPhongBan = ? WHERE MaPhongBan = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pb.getTenPhongBan());
            ps.setInt(2, pb.getMaPhongBan()); // ✅ Sửa lỗi thiếu MaPhongBan trong WHERE
            ps.executeUpdate();
        }
    }

    public void deletePhongBan(int maPhongBan) throws SQLException {
        String sql = "DELETE FROM phongban WHERE MaPhongBan = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhongBan);
            ps.executeUpdate();
        }
    }

    public List<QuanLyPhongBan> getAllPhongBan() throws SQLException {
        List<QuanLyPhongBan> list = new ArrayList<>();
        String sql = "SELECT * FROM phongban";
        try (Connection conn = JdbcHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new QuanLyPhongBan(rs.getInt("MaPhongBan"), rs.getString("TenPhongBan"))); // ✅ Sửa lỗi constructor
            }
        }
        return list;
    }

    // ✅ Hàm lấy tên phòng ban theo mã phòng ban
    public String getTenPhongBan(int maPhongBan) throws SQLException {
        String tenPhongBan = null;
        String sql = "SELECT TenPhongBan FROM phongban WHERE MaPhongBan = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setInt(1, maPhongBan);
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    tenPhongBan = rs.getString("TenPhongBan");
                }
            }
        }
        return tenPhongBan;
    }

    // ✅ Hàm lấy MaPhongBan theo tên phòng ban
    public int getMaPhongBanByTen(String tenPhongBan) throws SQLException {
        String sql = "SELECT MaPhongBan FROM phongban WHERE TenPhongBan = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setString(1, tenPhongBan);
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("MaPhongBan");
                }
            }
        }
        return -1; // Trả về -1 nếu không tìm thấy
    }
}
