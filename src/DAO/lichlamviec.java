package DAO;

import java.sql.*;
import java.util.*;
import Model.quanlylichlamviec;

public class lichlamviec {
    private Connection conn;

    public lichlamviec() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/quanlynhansu", "root", "buianh287");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insertLichLamViec(quanlylichlamviec llv) {
        String sql = "INSERT INTO lichlamviec (MaLichLam, NgayLam, ThangLam, NamLam, TenCaLam, TenPhongBan, MaNhanSu) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, llv.getMaLichLam());
            ps.setInt(2, llv.getNgayLam());
            ps.setInt(3, llv.getThangLam());
            ps.setInt(4, llv.getNamLam());
            ps.setString(5, llv.getTenCaLam());
            ps.setString(6, llv.getTenPB());
            ps.setString(7, llv.getMaNhanSu());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateLichLamViec(quanlylichlamviec llv) {
        String sql = "UPDATE lichlamviec SET NgayLam = ?, ThangLam = ?, NamLam = ?, TenCaLam = ?, TenPhongBan = ?, MaNhanSu = ? WHERE MaLichLam = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, llv.getNgayLam());
            ps.setInt(2, llv.getThangLam());
            ps.setInt(3, llv.getNamLam());
            ps.setString(4, llv.getTenCaLam());
            ps.setString(5, llv.getTenPB());
            ps.setString(6, llv.getMaNhanSu());
            ps.setString(7, llv.getMaLichLam());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteLichLamViec(String maLichLam) {
        String sql = "DELETE FROM lichlamviec WHERE MaLichLam = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLichLam);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<quanlylichlamviec> getAllLichLamViec() {
        List<quanlylichlamviec> list = new ArrayList<>();
        String sql = "SELECT * FROM lichlamviec";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                quanlylichlamviec llv = new quanlylichlamviec(
                    rs.getString("MaLichLam"),
                    rs.getInt("NgayLam"),
                    rs.getInt("ThangLam"),
                    rs.getInt("NamLam"),
                    rs.getString("TenCaLam"),
                    rs.getString("TenPhongBan"),
                    rs.getString("MaNhanSu")
                );
                list.add(llv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
