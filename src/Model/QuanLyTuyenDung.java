/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author Gigabyte
 */
public class QuanLyTuyenDung {
    private int maTuyenDung;
    private String viTri;
    private String tenUngVien;
    private String soDienThoai;
    private String email;
    private String trangThai;
    
    public QuanLyTuyenDung(){
        
    }

    public QuanLyTuyenDung(int maTuyenDung, String viTri, String tenUngVien, String soDienThoai, String email, String trangThai) {
        this.maTuyenDung = maTuyenDung;
        this.viTri = viTri;
        this.tenUngVien = tenUngVien;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.trangThai = trangThai;
    }

    public int getMaTuyenDung() {
        return maTuyenDung;
    }

    public void setMaTuyenDung(int maTuyenDung) {
        this.maTuyenDung = maTuyenDung;
    }

    public String getViTri() {
        return viTri;
    }

    public void setViTri(String viTri) {
        this.viTri = viTri;
    }

    public String getTenUngVien() {
        return tenUngVien;
    }

    public void setTenUngVien(String tenUngVien) {
        this.tenUngVien = tenUngVien;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
    
}
