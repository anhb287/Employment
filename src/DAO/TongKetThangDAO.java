package DAO;

import Model.QuanLyTongKetThang;
import JdbcHelper.JdbcHelper;
import java.sql.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class TongKetThangDAO {
 public List<QuanLyTongKetThang> getAllTongKetThang(java.sql.Date thang) throws SQLException {
    List<QuanLyTongKetThang> list = new ArrayList<>();
    String sql = "SELECT ns.TenNhanSu, c.MaNhanSu, MAX(MONTH(c.Ngay)) AS Thang, " +
                 "COUNT(DISTINCT c.Ngay) AS SoNgayLam, SUM(c.TangCa) AS TongGioTangCa, " +
                 "ns.LuongCoBan, " +
                 "(COUNT(DISTINCT c.Ngay) * ns.LuongCoBan + SUM(c.TangCa) * 50000) AS TongLuong " +
                 "FROM chamcong c " +
                 "JOIN nhansu ns ON c.MaNhanSu = ns.MaNhanSu " +
                 "WHERE c.Ngay BETWEEN ? AND ? " +
                 "GROUP BY c.MaNhanSu";

    try (PreparedStatement ps = JdbcHelper.prepareStatement(sql)) {
        // Lấy ngày đầu tháng và cuối tháng từ `thang`
        Calendar cal = Calendar.getInstance();
        cal.setTime(thang);
        cal.set(Calendar.DAY_OF_MONTH, 1); // Lấy ngày đầu tháng
        java.sql.Date startDate = new java.sql.Date(cal.getTimeInMillis());

        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH)); // Ngày cuối tháng
        java.sql.Date endDate = new java.sql.Date(cal.getTimeInMillis());

        // Gán tham số vào câu SQL
        ps.setDate(1, startDate);
        ps.setDate(2, endDate);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // Tạo đối tượng `QuanLyTongKetThang`
                QuanLyTongKetThang tk = new QuanLyTongKetThang(
                    rs.getString("MaNhanSu"),
                    rs.getString("TenNhanSu"),
                    startDate, // Sử dụng ngày bắt đầu tháng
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
}
