package Model;
import java.util.Date;

/**
 *
 * @author Gigabyte
 */
public class QuanLyChamCong {
    // private int maNhatKy;
    private String maNhanSu;
    private String tenNhanSu;  // Thêm trường tên nhân sự
    private Date ngay;
    private String gioVao;
    private String gioRa;
    private int soGioLam;
    private int tangCa;
    private String congViec;
    private float heSoLuong;
    private String trangThai;  // Thêm trường trạng thái

    public QuanLyChamCong() {
    }

    public QuanLyChamCong(String maNhanSu, String tenNhanSu, Date ngay, String gioVao, String gioRa, int soGioLam, int tangCa, String congViec, float heSoLuong, String trangThai) {
        //this.maNhatKy = maNhatKy;
        this.maNhanSu = maNhanSu;
        this.tenNhanSu = tenNhanSu;  // Khởi tạo tên nhân sự
        this.ngay = ngay;
        this.gioVao = gioVao;
        this.gioRa = gioRa;
        this.soGioLam = soGioLam;
        this.tangCa = tangCa;
        this.congViec = congViec;
        this.heSoLuong = heSoLuong;
        this.trangThai = trangThai;  // Khởi tạo trạng thái
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getTenNhanSu() {
        return tenNhanSu;
    }

    public void setTenNhanSu(String tenNhanSu) {
        this.tenNhanSu = tenNhanSu;
    }

    public String getMaNhanSu() { // Đổi từ int -> String
        return maNhanSu;
    }

    public void setMaNhanSu(String maNhanSu) { // Đổi từ int -> String
        this.maNhanSu = maNhanSu;
    }

    public Date getNgay() {
        return ngay;
    }

    public void setNgay(Date ngay) {
        this.ngay = ngay;
    }

    public String getGioVao() {
        return gioVao;
    }

    public void setGioVao(String gioVao) {
        this.gioVao = gioVao;
    }

    public String getGioRa() {
        return gioRa;
    }

    public void setGioRa(String gioRa) {
        this.gioRa = gioRa;
    }

    public int getSoGioLam() {
        return soGioLam;
    }

    public void setSoGioLam(int soGioLam) {
        this.soGioLam = soGioLam;
    }

    public int getTangCa() {
        return tangCa;
    }

    public void setTangCa(int tangCa) {
        this.tangCa = tangCa;
    }

    public String getCongViec() {
        return congViec;
    }

    public void setCongViec(String congViec) {
        this.congViec = congViec;
    }

    public float getHeSoLuong() {
        return heSoLuong;
    }

    public void setHeSoLuong(float heSoLuong) {
        this.heSoLuong = heSoLuong;
    }
}
