/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import DAO.TongKetThangDAO;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.sql.SQLException;

/**
 *
 * @author ACER
 */
public class QuanLyTongKetThang {

    private TongKetThangDAO dao;  // DAO để xử lý dữ liệu tổng kết tháng

    // Constructor khởi tạo DAO
    public QuanLyTongKetThang() {
        this.dao = new TongKetThangDAO();
    }

    // Phương thức load dữ liệu tổng kết tháng
    public void loadTongKetThangData() {
        try {
            // Tạo đối tượng Date cho tháng hiện tại
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.DAY_OF_MONTH, 1); // Đặt ngày là ngày đầu tháng
            Date currentMonth = new Date(calendar.getTimeInMillis());

            // Gọi phương thức getAllTongKetThang với đối số là currentMonth
            List<QuanLyTongKetThang> list = dao.getAllTongKetThang((java.sql.Date) currentMonth);

            // Tiến hành xử lý list dữ liệu ở đây
            for (QuanLyTongKetThang tk : list) {
                // Xử lý dữ liệu trong list
                System.out.println("MaNhanSu: " + tk.getMaNhanSu());
                System.out.println("TongLuong: " + tk.getTongLuong());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Getter và Setter cho các thuộc tính
    private String maNhanSu;
    private String tenNhanSu;
    private Date thang;
    private int soNgayLam;
    private float tongGioTangCa;
    private float heSoLuong;
    private float luongCoBan;
    private float luongTangCa;
    private float luongNgayLe;
    private float tongLuong;

    // Constructor
    public QuanLyTongKetThang(String maNhanSu, String tenNhanSu, Date thang, int soNgayLam, 
                               float tongGioTangCa, float heSoLuong, float luongCoBan, 
                               float luongTangCa, float luongNgayLe, float tongLuong) {
        this.maNhanSu = maNhanSu;
        this.tenNhanSu = tenNhanSu;
        this.thang = thang;
        this.soNgayLam = soNgayLam;
        this.tongGioTangCa = tongGioTangCa;
        this.heSoLuong = heSoLuong;
        this.luongCoBan = luongCoBan;
        this.luongTangCa = luongTangCa;
        this.luongNgayLe = luongNgayLe;
        this.tongLuong = tongLuong;
    }

    // Getter và Setter cho các thuộc tính
    public String getMaNhanSu() {
        return maNhanSu;
    }

    public void setMaNhanSu(String maNhanSu) {
        this.maNhanSu = maNhanSu;
    }

    public String getTenNhanSu() {
        return tenNhanSu;
    }

    public void setTenNhanSu(String tenNhanSu) {
        this.tenNhanSu = tenNhanSu;
    }

    public Date getThang() {
        return thang;
    }

    public void setThang(Date thang) {
        this.thang = thang;
    }

    public int getSoNgayLam() {
        return soNgayLam;
    }

    public void setSoNgayLam(int soNgayLam) {
        this.soNgayLam = soNgayLam;
    }

    public float getTongGioTangCa() {
        return tongGioTangCa;
    }

    public void setTongGioTangCa(float tongGioTangCa) {
        this.tongGioTangCa = tongGioTangCa;
    }

    public float getHeSoLuong() {
        return heSoLuong;
    }

    public void setHeSoLuong(float heSoLuong) {
        this.heSoLuong = heSoLuong;
    }

    public float getLuongCoBan() {
        return luongCoBan;
    }

    public void setLuongCoBan(float luongCoBan) {
        this.luongCoBan = luongCoBan;
    }

    public float getLuongTangCa() {
        return luongTangCa;
    }

    public void setLuongTangCa(float luongTangCa) {
        this.luongTangCa = luongTangCa;
    }

    public float getLuongNgayLe() {
        return luongNgayLe;
    }

    public void setLuongNgayLe(float luongNgayLe) {
        this.luongNgayLe = luongNgayLe;
    }

    public float getTongLuong() {
        return tongLuong;
    }

    public void setTongLuong(float tongLuong) {
        this.tongLuong = tongLuong;
    }
}