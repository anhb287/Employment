
package Model;
import java.util.Date;

public class QuanLyBaoHiem {
     private int maBaoHiem;
    private String TenNhanSu;
    private String loaiBaoHiem;
    private Date ngayCap;
    private Date ngayHetHan;

    public QuanLyBaoHiem() {
        
    }

    // Dùng cho insert (mã tự tăng)
    public QuanLyBaoHiem(String tenNhanSu, String loaiBaoHiem, Date ngayCap, Date ngayHetHan) {
        this.TenNhanSu = tenNhanSu;
        this.loaiBaoHiem = loaiBaoHiem;
        this.ngayCap = ngayCap;
        this.ngayHetHan = ngayHetHan;
    }

    // Dùng cho update, tìm kiếm
    public QuanLyBaoHiem(int maBaoHiem, String tenNhanSu, String loaiBaoHiem, Date ngayCap, Date ngayHetHan) {
        this.maBaoHiem = maBaoHiem;
        this.TenNhanSu = tenNhanSu;
        this.loaiBaoHiem = loaiBaoHiem;
        this.ngayCap = ngayCap;
        this.ngayHetHan = ngayHetHan;
    }

    public int getMaBaoHiem() {
        return maBaoHiem;
    }

    public void setMaBaoHiem(int maBaoHiem) {
        this.maBaoHiem = maBaoHiem;
    }
    
    public String getTenNhanSu() {
        return TenNhanSu;
    }

    public void setMaNhanSu(String TenNhanSu) {
        this.TenNhanSu = TenNhanSu;
    }

    public String getLoaiBaoHiem() {
        return loaiBaoHiem;
    }

    public void setLoaiBaoHiem(String loaiBaoHiem) {
        this.loaiBaoHiem = loaiBaoHiem;
    }

    public Date getNgayCap() {
        return ngayCap;
    }

    public void setNgayCap(Date ngayCap) {
        this.ngayCap = ngayCap;
    }

    public Date getNgayHetHan() {
        return ngayHetHan;
    }

    public void setNgayHetHan(Date ngayHetHan) {
        this.ngayHetHan = ngayHetHan;
    }
    
}
