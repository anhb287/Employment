package DAO;

import JdbcHelper.JdbcHelper;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Model.QuanLyChamCong;

public class ChamCongDAO {

    private Connection conn;

    public ChamCongDAO(Connection conn) {
        this.conn = conn;
    }

    // Thêm mới bản ghi chấm công
   public int insertChamCong(QuanLyChamCong cc) throws SQLException {
    String sql = "INSERT INTO chamcong (MaNhanSu, Ngay, GioVao, GioRa, SoGioLam, TangCa, CongViec, HeSoLuong, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
        ps.setString(1, cc.getMaNhanSu());
        ps.setDate(2, new java.sql.Date(cc.getNgay().getTime()));
        ps.setString(3, cc.getGioVao());
        ps.setString(4, cc.getGioRa());
        ps.setInt(5, cc.getSoGioLam());
        ps.setInt(6, cc.getTangCa());
        ps.setString(7, cc.getCongViec());
        ps.setFloat(8, cc.getHeSoLuong());
        ps.setString(9, cc.getTrangThai()); // Lưu trạng thái

        int affectedRows = ps.executeUpdate();
        if (affectedRows > 0) {
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1); // Lấy MaNhatKy vừa tạo
            }
        }
    }
    return -1; // Trả về -1 nếu có lỗi
}

    // Cập nhật bản ghi chấm công
    public void updateTrangThaiChamCong(int maNhatKy, String trangThai) throws SQLException {
    String sql = "UPDATE chamcong SET TrangThai = ? WHERE MaNhatKy = ?";
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, trangThai);
        ps.setInt(2, maNhatKy); // Mã chấm công
        int rowsAffected = ps.executeUpdate();
        if (rowsAffected == 0) {
            System.out.println("⚠️ Không tìm thấy MaNhatKy để cập nhật trạng thái!");
        } else {
            System.out.println("✅ Cập nhật trạng thái thành công!");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

    // Xóa bản ghi chấm công theo mã nhân sự
    public boolean xoaChamCong(String maNhanSu) {
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM ChamCong WHERE MaNhanSu = ?")) {
            ps.setString(1, maNhanSu);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0; // Nếu có ít nhất 1 dòng bị ảnh hưởng, trả về true
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Lấy tổng số giờ làm của nhân viên trong một tháng
    public int getTotalHoursWorked(String maNhanSu, int thang, int nam) {
        int totalHours = 0;
        String sql = "SELECT SUM(TIMESTAMPDIFF(HOUR, GioVao, GioRa)) AS TotalHours " +
                     "FROM ChamCong " +
"WHERE MaNhanSu = ? AND MONTH(Ngay) = ? AND YEAR(Ngay) = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanSu);
            ps.setInt(2, thang);
            ps.setInt(3, nam);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                totalHours = rs.getInt("TotalHours");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return totalHours;
    }

    // Lấy tổng số giờ làm của nhân viên trong một tháng và cập nhật bảng tổng kết tháng
    public void updateTongKetThang(String maNhanSu, int thang, int nam) {
        int totalHours = getTotalHoursWorked(maNhanSu, thang, nam);

        String sql = "INSERT INTO TongKetThang (MaNhanSu, ThangLuong, Nam, TongGioLam) VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE TongGioLam = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanSu);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            ps.setInt(4, totalHours);
            ps.setInt(5, totalHours);  // Cập nhật số giờ làm nếu đã có dữ liệu

            ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Lấy tất cả dữ liệu chấm công
   public List<QuanLyChamCong> getAllChamCong() throws SQLException {
    List<QuanLyChamCong> list = new ArrayList<>();
    String sql = "SELECT c.MaNhanSu, n.TenNhanSu, c.Ngay, c.GioVao, c.GioRa, c.SoGioLam, c.TangCa, c.CongViec, c.HeSoLuong, c.TrangThai " +
                 "FROM chamcong c " +
                 "JOIN nhansu n ON c.MaNhanSu = n.MaNhanSu";
    try (Connection conn = JdbcHelper.getConnection();
         Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
        while (rs.next()) {
            QuanLyChamCong cc = new QuanLyChamCong(
                    rs.getString("MaNhanSu"),
                    rs.getString("TenNhanSu"),
                    rs.getDate("Ngay"),
                    rs.getString("GioVao"),
                    rs.getString("GioRa"),
                    rs.getInt("SoGioLam"),
                    rs.getInt("TangCa"),
                    rs.getString("CongViec"),
                    rs.getFloat("HeSoLuong"),
                    rs.getString("TrangThai") // Lấy trạng thái
            );
            list.add(cc);
        }
    }
    return list;
}

    // Tính tổng số giờ làm của nhân viên trong tháng
   // Tính tổng số giờ làm của nhân viên trong tháng
    public float tinhTongGioLamThang(String maNV, int thang, int nam) {
        String sql = "SELECT SUM(TIMESTAMPDIFF(HOUR, GioVao, GioRa)) AS TongGioLam "
                   + "FROM ChamCong "
                   + "WHERE MaNhanSu = ? AND MONTH(Ngay) = ? AND YEAR(Ngay) = ?";
        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNV);
            ps.setInt(2, thang);
            ps.setInt(3, nam);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getFloat("TongGioLam");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0; // Nếu không có kết quả
    }
}