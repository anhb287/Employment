package Model;

public class quanlylichlamviec {
    private String maLichLam;
    private int ngayLam;
    private int thangLam;
    private int namLam;
    private String tenCaLam;
    private String tenPB;
    private String maNhanSu;

    public quanlylichlamviec() {}

    public quanlylichlamviec(String maLichLam, int ngayLam, int thangLam, int namLam, String tenCaLam, String tenPB, String maNhanSu) {
        this.maLichLam = maLichLam;
        this.ngayLam = ngayLam;
        this.thangLam = thangLam;
        this.namLam = namLam;
        this.tenCaLam = tenCaLam;
        this.tenPB = tenPB;
        this.maNhanSu = maNhanSu;
    }

    public String getMaLichLam() { return maLichLam; }
    public void setMaLichLam(String maLichLam) { this.maLichLam = maLichLam; }

    public int getNgayLam() { return ngayLam; }
    public void setNgayLam(int ngayLam) { this.ngayLam = ngayLam; }

    public int getThangLam() { return thangLam; }
    public void setThangLam(int thangLam) { this.thangLam = thangLam; }

    public int getNamLam() { return namLam; }
    public void setNamLam(int namLam) { this.namLam = namLam; }

    public String getTenCaLam() { return tenCaLam; }
    public void setTenCaLam(String tenCaLam) { this.tenCaLam = tenCaLam; }

    public String getTenPB() { return tenPB; }
    public void setTenPB(String tenPB) { this.tenPB = tenPB; }

    public String getMaNhanSu() { return maNhanSu; }
    public void setMaNhanSu(String maNhanSu) { this.maNhanSu = maNhanSu; }
}
