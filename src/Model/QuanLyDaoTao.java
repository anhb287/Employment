/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;
import java.util.Date;
/**
 *
 * @author Gigabyte
 */
public class QuanLyDaoTao {
    private int maDaoTao;
    private int maNhanSu;
    private String tenKhoaHoc;
    private Date ngayBatDau;
    private Date ngayKetThuc;
    
    public QuanLyDaoTao(){
        
    }

    public QuanLyDaoTao(int maDaoTao, int maNhanSu, String tenKhoaHoc, Date ngayBatDau, Date ngayKetThuc) {
        this.maDaoTao = maDaoTao;
        this.maNhanSu = maNhanSu;
        this.tenKhoaHoc = tenKhoaHoc;
        this.ngayBatDau = ngayBatDau;
        this.ngayKetThuc = ngayKetThuc;
    }

    public int getMaDaoTao() {
        return maDaoTao;
    }

    public void setMaDaoTao(int maDaoTao) {
        this.maDaoTao = maDaoTao;
    }

    public int getMaNhanSu() {
        return maNhanSu;
    }

    public void setMaNhanSu(int maNhanSu) {
        this.maNhanSu = maNhanSu;
    }

    public String getTenKhoaHoc() {
        return tenKhoaHoc;
    }

    public void setTenKhoaHoc(String tenKhoaHoc) {
        this.tenKhoaHoc = tenKhoaHoc;
    }

    public Date getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(Date ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }

    public Date getNgayKetThuc() {
        return ngayKetThuc;
    }

    public void setNgayKetThuc(Date ngayKetThuc) {
        this.ngayKetThuc = ngayKetThuc;
    }
    
}
