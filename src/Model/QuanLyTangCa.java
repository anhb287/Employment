
package Model;

import java.sql.Timestamp;
import java.util.Date;
import java.sql.Time;

/**
 *
 * @author Gigabyte
 */
public class QuanLyTangCa {
    private int maTangCa;
    private String maNhanSu;
    private Date ngayTangCa;
    private Time gioBatDau;
    private Time gioKetThuc;
    private Timestamp tongGioTangCa;
    
    public QuanLyTangCa(){
        
    }

    public QuanLyTangCa(int maTangCa, String maNhanSu, Date ngayTangCa, Time gioBatDau, Time gioKetThuc, Timestamp tongGioTangCa) {
        this.maTangCa = maTangCa;
        this.maNhanSu = maNhanSu;
        this.ngayTangCa = ngayTangCa;
        this.gioBatDau = gioBatDau;
        this.gioKetThuc = gioKetThuc;
        this.tongGioTangCa = tongGioTangCa;
    }

    public int getMaTangCa() {
        return maTangCa;
    }

    public void setMaTangCa(int maTangCa) {
        this.maTangCa = maTangCa;
    }

    public String getMaNhanSu() {
        return maNhanSu;
    }

    public void setMaNhanSu(String maNhanSu) {
        this.maNhanSu = maNhanSu;
    }

    public Date getNgayTangCa() {
        return ngayTangCa;
    }

    public void setNgayTangCa(Date ngayTangCa) {
        this.ngayTangCa = ngayTangCa;
    }

    public Time getGioBatDau() {
        return gioBatDau;
    }

    public void setGioBatDau(Time gioBatDau) {
        this.gioBatDau = gioBatDau;
    }

    public Time getGioKetThuc() {
        return gioKetThuc;
    }

    public void setGioKetThuc(Time gioKetThuc) {
        this.gioKetThuc = gioKetThuc;
    }

    public Timestamp getTongGioTangCa()  {
        return tongGioTangCa;
    }

    public void setTongGioTangCa(Timestamp tongGioTangCa) {
        this.tongGioTangCa = tongGioTangCa;
    }
    
}

