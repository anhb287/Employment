package DAO;


import java.sql.*;
import java.util.ArrayList;
import Model.QuanLyTangCa;
import java.sql.Timestamp;
import java.util.List;



public class TangCaDAO {
    private Connection conn;

    public TangCaDAO(Connection conn) {
        this.conn = conn;
    }

    public void insertTangCa(QuanLyTangCa tangCa) throws SQLException {
        String sql = "INSERT INTO TangCa (MaNhanSu, NgayTangCa, GioBatDau, GioKetThuc, TongGioTangCa) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tangCa.getMaNhanSu());
            stmt.setDate(2, new java.sql.Date(tangCa.getNgayTangCa().getTime()));
            stmt.setTime(3, tangCa.getGioBatDau());
            stmt.setTime(4, tangCa.getGioKetThuc());
            stmt.setTimestamp(5, tangCa.getTongGioTangCa());
            stmt.executeUpdate();
        }
    }

    public void updateTangCa(QuanLyTangCa tangCa) throws SQLException {
        String sql = "UPDATE TangCa SET MaNhanSu=?, NgayTangCa=?, GioBatDau=?, GioKetThuc=?, TongGioTangCa=? WHERE MaTangCa=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tangCa.getMaNhanSu());
            stmt.setDate(2, new java.sql.Date(tangCa.getNgayTangCa().getTime()));
            stmt.setTime(3, tangCa.getGioBatDau());
            stmt.setTime(4, tangCa.getGioKetThuc());
            stmt.setTimestamp(5, tangCa.getTongGioTangCa());
            stmt.setInt(6, tangCa.getMaTangCa());
            stmt.executeUpdate();
        }
    }

    public void deleteTangCa(int maTangCa) throws SQLException {
        String sql = "DELETE FROM TangCa WHERE MaTangCa=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, maTangCa);
            stmt.executeUpdate();
        }
    }

    public QuanLyTangCa getTangCaById(int maTangCa) throws SQLException {
        String sql = "SELECT * FROM TangCa WHERE MaTangCa=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, maTangCa);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                QuanLyTangCa tangCa = new QuanLyTangCa();
                tangCa.setMaTangCa(rs.getInt("MaTangCa"));
                tangCa.setMaNhanSu(rs.getString("MaNhanSu"));
                tangCa.setNgayTangCa(rs.getDate("NgayTangCa"));
                tangCa.setGioBatDau(rs.getTime("GioBatDau"));
                tangCa.setGioKetThuc(rs.getTime("GioKetThuc"));
                tangCa.setTongGioTangCa(rs.getTimestamp("TongGioTangCa"));
                return tangCa;
            }
        }
        return null;
    }

    public List<QuanLyTangCa> getAllTangCa() throws SQLException {
        List<QuanLyTangCa> list = new ArrayList<>();
        String sql = "SELECT * FROM TangCa";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                QuanLyTangCa tangCa = new QuanLyTangCa();
                tangCa.setMaTangCa(rs.getInt("MaTangCa"));
                tangCa.setMaNhanSu(rs.getString("MaNhanSu"));
                tangCa.setNgayTangCa(rs.getDate("NgayTangCa"));
                tangCa.setGioBatDau(rs.getTime("GioBatDau"));
                tangCa.setGioKetThuc(rs.getTime("GioKetThuc"));
                tangCa.setTongGioTangCa(rs.getTimestamp("TongGioTangCa"));
                list.add(tangCa);
            }
        }
        return list;
    }
}
