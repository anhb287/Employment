/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;


public class QuanLyLuong {
    private String maNhanSu;
    private String tenNhanSu; // Thêm tên nhân sự
    private int thang;
    private int soNgayLam;
    private float tongGioTangCa;
    private float heSoLuong;
    private float tongLuong;

    public QuanLyLuong(String maNhanSu, String tenNhanSu, int thang, int soNgayLam, float tongGioTangCa, float heSoLuong, float tongLuong) {
        this.maNhanSu = maNhanSu;
        this.tenNhanSu = tenNhanSu;
        this.thang = thang;
        this.soNgayLam = soNgayLam;
        this.tongGioTangCa = tongGioTangCa;
        this.heSoLuong = heSoLuong;
        this.tongLuong = tongLuong;
    }

    public String getMaNhanSu() { return maNhanSu; }
    public String getTenNhanSu() { return tenNhanSu; }
    public int getThang() { return thang; }
    public int getSoNgayLam() { return soNgayLam; }
    public float getTongGioTangCa() { return tongGioTangCa; }
    public float getHeSoLuong() { return heSoLuong; }
    public float getTongLuong() { return tongLuong; }
}
