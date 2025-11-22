package View;

import DAO.PhongBanDAO;
import DAO.lichlamviec;
import JdbcHelper.JdbcHelper;
import Model.quanlylichlamviec;
import java.awt.HeadlessException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class Lichlamviec_Form extends javax.swing.JInternalFrame {
    private lichlamviec lichlamviecDAO = new lichlamviec(); // Thêm dòng này ở đầu class
    private final HashMap<String, Integer> phongBanMap = new HashMap<>();
    private PhongBanDAO phongBanDAO = new PhongBanDAO();
    private List<quanlylichlamviec> danhSachLichLamViec = new lichlamviec().getAllLichLamViec();
    private String userRole;

    
    public Lichlamviec_Form() {
        initComponents();
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        BasicInternalFrameUI ui = (BasicInternalFrameUI) this.getUI();
        ui.setNorthPane(null);
        fillTableLLV();
        loadCaLamToComboBoxllv();
        loadPhongBanToComboBoxLLV();
       
    }
    
   public Lichlamviec_Form(String role) {
    this(); 
    this.userRole = role;
    System.out.println("Constructor được gọi với role: " + role);

    if ("nhanvien".equalsIgnoreCase(userRole)) {
        System.out.println("Ẩn các nút cho nhân viên");
        btnThem.setVisible(false);
        btnXoa.setVisible(false);
    }
}

    
    // Phần Form Lịch Làm Việc
            public void fillToTableLichLam(int index) {
    if (index >= 0 && index < tbLichLam.getRowCount()) { // Kiểm tra index hợp lệ
        txtNgayLam.setText(String.valueOf(tbLichLam.getValueAt(index, 0))); 
        txtThangLam.setText(String.valueOf(tbLichLam.getValueAt(index, 1))); 
        txtNamLam.setText(String.valueOf(tbLichLam.getValueAt(index, 2))); 
        cboCaLam.setSelectedItem(String.valueOf(tbLichLam.getValueAt(index, 3)));
        cboTenPB.setSelectedItem(String.valueOf(tbLichLam.getValueAt(index, 4)));
    } else {
        JOptionPane.showMessageDialog(null, "Vui lòng chọn một dòng trong bảng!", "Thông báo", JOptionPane.WARNING_MESSAGE);
    }
}
       // Hàm hiển thị danh sách lịch làm việc lên bảng
    private void fillTableLLV() {
    DefaultTableModel model = (DefaultTableModel) tbLichLam.getModel();
    model.setRowCount(0); // Xóa dữ liệu cũ

    String sql = "SELECT NgayLam, ThangLam, NamLam, TenCaLam, TenPhongBan, MaNhanSu FROM lichlamviec";

    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement pstm = conn.prepareStatement(sql);
         ResultSet rs = pstm.executeQuery()) {

        while (rs.next()) {
            String maNV = rs.getString("MaNhanSu");

            // Nếu MaNhanSu là NULL, thay thế bằng chuỗi rỗng
            if (rs.wasNull() || maNV == null) {
                maNV = "";
            }

            model.addRow(new Object[]{
                rs.getInt("NgayLam"),
                rs.getInt("ThangLam"),
                rs.getInt("NamLam"),
                rs.getString("TenCaLam"),
                rs.getString("TenPhongBan"),
                maNV  // Thêm cột Mã Nhân Sự
            });
        }

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Không có lịch làm việc nào!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Lỗi khi tải lịch làm việc: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}


     // Load danh sách phòng ban vào ComboBox
     public void loadPhongBanToComboBoxLLV() {
         if (cboTenPB == null) {
             JOptionPane.showMessageDialog(null, "Lỗi: cboTenPB chưa được khởi tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
             return;
         }

         cboTenPB.removeAllItems();
         phongBanMap.clear();

         String sql = "SELECT TenPhongBan FROM phongban";

         try (Connection conn = JdbcHelper.getConnection();
              PreparedStatement pstm = conn.prepareStatement(sql);
              ResultSet rs = pstm.executeQuery()) {

             while (rs.next()) {
                 String tenPhongBan = rs.getString("TenPhongBan").trim();
                 cboTenPB.addItem(tenPhongBan);
                 phongBanMap.put(tenPhongBan, 1);
             }

             if (phongBanMap.isEmpty()) {
                 JOptionPane.showMessageDialog(null, "Không có phòng ban nào trong database!", "Lỗi", JOptionPane.ERROR_MESSAGE);
             }

         } catch (SQLException e) {
             JOptionPane.showMessageDialog(null, "Lỗi khi tải danh sách phòng ban: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
         }
     }

    // Load danh sách ca làm vào ComboBox
    public void loadCaLamToComboBoxllv() {
        if (cboCaLam == null) {
            JOptionPane.showMessageDialog(null, "Lỗi: cboCaLam chưa được khởi tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        cboCaLam.removeAllItems();

        String sql = "SELECT TenCaLam FROM calam";

        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {
                cboCaLam.addItem(rs.getString("TenCaLam"));
            }

            if (cboCaLam.getItemCount() == 0) {
                JOptionPane.showMessageDialog(null, "Không có ca làm nào, vui lòng kiểm tra dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi tải danh sách ca làm: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
           private void sapXepLichLamViec() {
    DefaultTableModel model = (DefaultTableModel) tbLichLam.getModel();
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    // Nếu các cột "Năm" (chỉ số 2) và "Tháng" (chỉ số 1) được lưu dưới dạng Integer,
    // chúng ta sử dụng comparator cho Integer (hoặc có thể bỏ đi vì Integer sắp xếp tự nhiên)
    sorter.setComparator(2, new Comparator<Integer>() {
        @Override
        public int compare(Integer o1, Integer o2) {
            return Integer.compare(o1, o2);
        }
    });
    sorter.setComparator(1, new Comparator<Integer>() {
        @Override
        public int compare(Integer o1, Integer o2) {
            return Integer.compare(o1, o2);
        }
    });

    List<RowSorter.SortKey> sortKeys = new ArrayList<>();
    // Sắp xếp theo năm tăng dần (cột 2)
    sortKeys.add(new RowSorter.SortKey(2, SortOrder.ASCENDING));
    // Sau đó sắp xếp theo tháng tăng dần (cột 1)
    sortKeys.add(new RowSorter.SortKey(1, SortOrder.ASCENDING));

    sorter.setSortKeys(sortKeys);
    tbLichLam.setRowSorter(sorter);
    sorter.sort();
}



    private int laySoNgayTrongThang(int thang, int nam) {
    switch (thang) {
        case 4: case 6: case 9: case 11: return 30;
        case 2: return (nam % 4 == 0 && (nam % 100 != 0 || nam % 400 == 0)) ? 29 : 28; // Năm nhuận
        default: return 31;
    }
}

private boolean kiemTraNgayThangNam(int ngay, int thang, int nam) {
    if (thang < 1 || thang > 12) return false; // Tháng không hợp lệ
    if (nam < 1900 || nam > 2100) return false; // Giới hạn năm hợp lệ

    int ngayToiDa = laySoNgayTrongThang(thang, nam);
    return ngay >= 1 && ngay <= ngayToiDa; // Kiểm tra ngày có hợp lệ trong tháng không
}

private boolean daTonTaiLichLamViecTrongDB(int ngay, int thang, int nam, String tenPhongBan, String maNhanSu) {
    String sql;
    if (maNhanSu != null) {
        sql = "SELECT COUNT(*) FROM lichlamviec WHERE NgayLam = ? AND ThangLam = ? AND NamLam = ? AND TenPhongBan = ? AND MaNhanSu = ?";
    } else {
        sql = "SELECT COUNT(*) FROM lichlamviec WHERE NgayLam = ? AND ThangLam = ? AND NamLam = ? AND TenPhongBan = ? AND MaNhanSu IS NULL";
    }

    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, ngay);
        stmt.setInt(2, thang);
        stmt.setInt(3, nam);
        stmt.setString(4, tenPhongBan);
        if (maNhanSu != null) {
            stmt.setString(5, maNhanSu);
        }

        ResultSet rs = stmt.executeQuery();
        return rs.next() && rs.getInt(1) > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return true; // Nếu lỗi, coi như đã tồn tại để tránh thêm sai
    }
}
private void themLichLamViec(int ngay, int thang, int nam, String caLam, String tenPB, String maNV, boolean phanCaChoNhanVien) {
    if (!kiemTraNgayThangNam(ngay, thang, nam)) {
        JOptionPane.showMessageDialog(null, "Lỗi: Ngày, tháng, năm không hợp lệ!", "Lỗi nhập", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int soNgayTrongThang = laySoNgayTrongThang(thang, nam);
    List<Integer> danhSachChuNhat = new ArrayList<>();
    List<Integer> danhSachTrung = new ArrayList<>();
    int soNgayDuocThem = 0;

    String sql;
    if (phanCaChoNhanVien) {
        sql = "INSERT INTO lichlamviec (NgayLam, ThangLam, NamLam, TenCaLam, TenPhongBan, MaNhanSu) VALUES (?, ?, ?, ?, ?, ?)";
    } else {
        sql = "INSERT INTO lichlamviec (NgayLam, ThangLam, NamLam, TenCaLam, TenPhongBan) VALUES (?, ?, ?, ?, ?)";
    }

    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        for (int i = ngay; i <= soNgayTrongThang; i++) {
            Calendar calendar = Calendar.getInstance();
            calendar.set(nam, thang - 1, i);

            if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                danhSachChuNhat.add(i); // vẫn xử lý để lưu nếu sau này dùng lại
                continue;
            }

            boolean daTonTai = daTonTaiLichLamViecTrongDB(i, thang, nam, tenPB, phanCaChoNhanVien ? maNV : null);
            if (daTonTai) {
                danhSachTrung.add(i); // vẫn xử lý để lưu nếu cần debug
                continue;
            }

            stmt.setInt(1, i);
            stmt.setInt(2, thang);
            stmt.setInt(3, nam);
            stmt.setString(4, caLam);
            stmt.setString(5, tenPB);
            if (phanCaChoNhanVien) {
                stmt.setString(6, maNV);
            }

            stmt.executeUpdate();
            soNgayDuocThem++;
        }

        sapXepLichLamViec();
        fillTableLLV();

        if (soNgayDuocThem > 0) {
            JOptionPane.showMessageDialog(null, "Phân ca thành công cho phòng ban: " + tenPB, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder thongBao = new StringBuilder("Không có ngày nào được thêm vào lịch làm việc!\n"
                    + "Vì ngày đã có trong lịch làm việc!");

            // Nếu muốn dùng lại đoạn này, chỉ cần bỏ comment
            /*
            if (!danhSachChuNhat.isEmpty()) {
                thongBao.append("Ngày Chủ Nhật không được thêm: ");
                for (Integer n : danhSachChuNhat) {
                    thongBao.append(n).append(" ");
                }
                thongBao.append("\n");
            }

            if (!danhSachTrung.isEmpty()) {
                thongBao.append("Những ngày đã tồn tại lịch làm việc: ");
                for (Integer n : danhSachTrung) {
                    thongBao.append(n).append(" ");
                }
            }
            */

            JOptionPane.showMessageDialog(null, thongBao.toString(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(null, "Lỗi khi thêm lịch làm việc!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}



private void xoaLichLamViec() {
    int selectedRow = tbLichLam.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(null, "Vui lòng chọn một dòng để xóa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc muốn xóa lịch làm việc này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    int ngay = (int) tbLichLam.getValueAt(selectedRow, 0);
    int thang = (int) tbLichLam.getValueAt(selectedRow, 1);
    int nam = (int) tbLichLam.getValueAt(selectedRow, 2);
    String caLam = (String) tbLichLam.getValueAt(selectedRow, 3);
    String tenPhongBan = (String) tbLichLam.getValueAt(selectedRow, 4);

    String sql = "DELETE FROM lichlamviec WHERE NgayLam = ? AND ThangLam = ? AND NamLam = ? AND TenCaLam = ? AND TenPhongBan = ?";
    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, ngay);
        stmt.setInt(2, thang);
        stmt.setInt(3, nam);
        stmt.setString(4, caLam);
        stmt.setString(5, tenPhongBan);

        if (stmt.executeUpdate() > 0) {
            JOptionPane.showMessageDialog(null, "Xóa thành công!");
            fillTableLLV();
        } else {
            JOptionPane.showMessageDialog(null, "Không có dòng nào bị xóa!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(null, "Lỗi khi xóa: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
   private void timKiemLichLamViec() {
    DefaultTableModel model = (DefaultTableModel) tbLichLam.getModel();
    model.setRowCount(0);

    int ngay = -1, thang = -1, nam = -1;
    try {
        ngay = Integer.parseInt(txtNgayLam.getText().trim());
        thang = Integer.parseInt(txtThangLam.getText().trim());
        nam = Integer.parseInt(txtNamLam.getText().trim());
    } catch (NumberFormatException ignored) {}

    String sql;
    boolean isNhanVienSelected = rdoNhanVien.isSelected();
    String maNV = "";

    if (isNhanVienSelected) {
        maNV = JOptionPane.showInputDialog(null, "Nhập Mã Nhân Viên:", "Nhập dữ liệu", JOptionPane.QUESTION_MESSAGE);
        if (maNV == null || maNV.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập Mã Nhân Viên để tìm kiếm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        sql = "SELECT * FROM lichlamviec WHERE (NgayLam = ? OR ? = -1) AND (ThangLam = ? OR ? = -1) AND (NamLam = ? OR ? = -1) AND MaNhanSu = ?";
    } else {
        sql = "SELECT * FROM lichlamviec WHERE (NgayLam = ? OR ? = -1) AND (ThangLam = ? OR ? = -1) AND (NamLam = ? OR ? = -1)";
    }

    try (Connection conn = JdbcHelper.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, ngay);
        stmt.setInt(2, ngay);
        stmt.setInt(3, thang);
        stmt.setInt(4, thang);
        stmt.setInt(5, nam);
        stmt.setInt(6, nam);

        if (isNhanVienSelected) {
            stmt.setString(7, maNV);
        }

        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("NgayLam"),
                rs.getInt("ThangLam"),
                rs.getInt("NamLam"),
                rs.getString("TenCaLam"),
                rs.getString("TenPhongBan"),
                rs.getString("MaNhanSu")
            });
        }

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Không tìm thấy lịch làm việc nào!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(null, "Lỗi khi tìm kiếm: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}



 // Hàm phân ca cho phòng ban (Không có mã nhân viên)
    private void phanCaChoPhongBan(int ngay, int thang, int nam, String caLam, String tenPB) {
    // Kiểm tra xem phòng ban có nhân viên không
    String sqlCheck = "SELECT COUNT(*) FROM phongban WHERE TenPhongBan = ?";
    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement stmtCheck = conn.prepareStatement(sqlCheck)) {

        stmtCheck.setString(1, tenPB);
        ResultSet rsCheck = stmtCheck.executeQuery();
        if (rsCheck.next() && rsCheck.getInt(1) > 0) {
            // Nếu phòng ban có nhân viên → Thêm ca làm việc cho phòng ban (Không có MaNhanSu)
            themLichLamViec(ngay, thang, nam, caLam, tenPB, null, false);
//            JOptionPane.showMessageDialog(null, "Phân ca thành công cho phòng ban: " + tenPB);
            fillTableLLV(); // Cập nhật bảng
        } else {
            JOptionPane.showMessageDialog(null, " Không có nhân viên nào trong phòng ban " + tenPB, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        }

    } catch (SQLException ex) {
        ex.printStackTrace(); // In lỗi ra console để debug
        JOptionPane.showMessageDialog(null, "Lỗi khi phân ca cho phòng ban: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}




// Kiểm tra mã nhân viên có tồn tại không
private boolean kiemTraTonTaiMaNV(String maNV) {
    String sql = "SELECT COUNT(*) FROM nhansu WHERE MaNhanSu = ?";

    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, maNV);
        ResultSet rs = stmt.executeQuery();
        return rs.next() && rs.getInt(1) > 0;

    } catch (SQLException ex) {
        return false;
    }
}


// Hàm xử lý phân ca chung
private void xuLyPhanCa() {
    int ngay, thang, nam;
    try {
        ngay = Integer.parseInt(txtNgayLam.getText().trim());
        thang = Integer.parseInt(txtThangLam.getText().trim());
        nam = Integer.parseInt(txtNamLam.getText().trim());
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(null, "Vui lòng nhập đúng định dạng số cho ngày, tháng, năm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Lấy lại danh sách lịch làm việc mới nhất
    danhSachLichLamViec = new lichlamviec().getAllLichLamViec();

    String caLam = (String) cboCaLam.getSelectedItem();
    String tenPhongBan = (String) cboTenPB.getSelectedItem();
    if (tenPhongBan == null || tenPhongBan.trim().isEmpty()) {
        JOptionPane.showMessageDialog(null, "Vui lòng chọn phòng ban hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    if (rdoNhanVien.isSelected()) {
        String maNV = JOptionPane.showInputDialog(null, "Nhập mã nhân viên:");
        if (maNV == null || maNV.trim().isEmpty() || !kiemTraTonTaiMaNV(maNV)) {
            JOptionPane.showMessageDialog(null, "Mã nhân viên không hợp lệ hoặc không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Kiểm tra trùng lịch
        if (daCoLichLamViecNhanVien(maNV, ngay, thang, nam)) {
            JOptionPane.showMessageDialog(null, "Nhân viên này đã có lịch làm việc trong ngày này!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        themLichLamViec(ngay, thang, nam, caLam, tenPhongBan, maNV, true);

    } else if (rdoPhongBan.isSelected()) {
        if (daCoLichLamViecPhongBan(tenPhongBan, ngay, thang, nam)) {
            JOptionPane.showMessageDialog(null, "Phòng ban này đã có lịch làm việc trong ngày này!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        phanCaChoPhongBan(ngay, thang, nam, caLam, tenPhongBan);
    } else {
        JOptionPane.showMessageDialog(null, "Vui lòng chọn phương thức phân ca!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
private boolean daCoLichLamViecNhanVien(String maNV, int ngay, int thang, int nam) {
    for (quanlylichlamviec llv : danhSachLichLamViec) {
        if (llv.getMaNhanSu().equals(maNV)
            && llv.getNgayLam() == ngay
            && llv.getThangLam() == thang
            && llv.getNamLam() == nam) {
            return true;
        }
    }
    return false;
}

private boolean daCoLichLamViecPhongBan(String tenPB, int ngay, int thang, int nam) {
    for (quanlylichlamviec llv : danhSachLichLamViec) {
        if (llv.getTenPB().equalsIgnoreCase(tenPB)
            && llv.getNgayLam() == ngay
            && llv.getThangLam() == thang
            && llv.getNamLam() == nam) {
            return true;
        }
    }
    return false;
}

    
    
private void reloadLichLamViec() {
    int confirm = JOptionPane.showConfirmDialog(null, "Bạn có muốn làm mới lại dữ liệu lịch làm việc không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
    if (confirm == JOptionPane.YES_OPTION) {
        try {
            Connection conn = JdbcHelper.getConnection();
            String sql = "SELECT * FROM lichlamviec";
            PreparedStatement pstm = conn.prepareStatement(sql);
            ResultSet rs = pstm.executeQuery();
            DefaultTableModel model = (DefaultTableModel) tbLichLam.getModel();
            model.setRowCount(0); // Xóa dữ liệu cũ trên bảng

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("NgayLam"),
                    rs.getInt("ThangLam"),
                    rs.getInt("NamLam"),
                    rs.getString("TenCaLam"),
                    rs.getString("TenPhongBan"),
                    rs.getString("MaNhanSu")
                });
            }

            // Xóa trắng các ô nhập liệu (nếu có)
            txtNgayLam.setText("");
            txtThangLam.setText("");
            txtNamLam.setText("");
            cboCaLam.setSelectedIndex(0);
            cboTenPB.setSelectedIndex(0);

            rs.close();
            pstm.close();
            conn.close();

            JOptionPane.showMessageDialog(null, "Dữ liệu lịch làm việc đã được làm mới thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi tải lại dữ liệu lịch làm việc! Vui lòng thử lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}


   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lbLichLam = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        txtNgayLam = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        txtThangLam = new javax.swing.JTextField();
        txtNamLam = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        cboCaLam = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        cboTenPB = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        rdoPhongBan = new javax.swing.JRadioButton();
        rdoNhanVien = new javax.swing.JRadioButton();
        btnThem = new javax.swing.JButton();
        btnTaiLaiLLV = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbLichLam = new javax.swing.JTable();
        btnNgayLe = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(1978, 870));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbLichLam.setBackground(new java.awt.Color(204, 255, 255));
        lbLichLam.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        lbLichLam.setForeground(new java.awt.Color(51, 51, 51));
        lbLichLam.setText("Lịch Làm Việc Trong Tháng ");
        getContentPane().add(lbLichLam, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 0, -1, 30));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(51, 51, 51));
        jLabel14.setText("Ngày làm");
        getContentPane().add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 53, -1, -1));

        txtNgayLam.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        getContentPane().add(txtNgayLam, new org.netbeans.lib.awtextra.AbsoluteConstraints(103, 48, 70, -1));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(51, 51, 51));
        jLabel15.setText("Tháng làm");
        getContentPane().add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(178, 53, -1, -1));

        txtThangLam.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        getContentPane().add(txtThangLam, new org.netbeans.lib.awtextra.AbsoluteConstraints(256, 48, 70, -1));

        txtNamLam.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        getContentPane().add(txtNamLam, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 50, 72, -1));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(51, 51, 51));
        jLabel16.setText("Năm làm");
        getContentPane().add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(331, 53, -1, -1));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(51, 51, 51));
        jLabel17.setText("Tên ca làm");
        getContentPane().add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 83, -1, -1));

        cboCaLam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chưa có thông tin" }));
        cboCaLam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboCaLamActionPerformed(evt);
            }
        });
        getContentPane().add(cboCaLam, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, 201, 30));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(51, 51, 51));
        jLabel18.setText("Tên Phòng Ban");
        getContentPane().add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(256, 83, -1, -1));

        cboTenPB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chưa có thông tin" }));
        getContentPane().add(cboTenPB, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 110, 210, 30));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Chọn Đối Tượng Cần Phân Ca");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 80, 210, -1));

        rdoPhongBan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rdoPhongBan.setForeground(new java.awt.Color(102, 102, 102));
        rdoPhongBan.setText("Phân ca làm cho phòng ban");
        rdoPhongBan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoPhongBanActionPerformed(evt);
            }
        });
        getContentPane().add(rdoPhongBan, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 110, 214, 30));

        rdoNhanVien.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rdoNhanVien.setForeground(new java.awt.Color(102, 102, 102));
        rdoNhanVien.setText("Phân ca làm cho nhân viên ");
        rdoNhanVien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoNhanVienActionPerformed(evt);
            }
        });
        getContentPane().add(rdoNhanVien, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 110, 211, 30));

        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });
        getContentPane().add(btnThem, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 150, -1, -1));

        btnTaiLaiLLV.setText("Tải Lại ");
        btnTaiLaiLLV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiLLVActionPerformed(evt);
            }
        });
        getContentPane().add(btnTaiLaiLLV, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 150, -1, -1));

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });
        getContentPane().add(btnXoa, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 150, -1, -1));

        btnTim.setText("Tìm Kiếm");
        btnTim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimActionPerformed(evt);
            }
        });
        getContentPane().add(btnTim, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 150, -1, -1));

        tbLichLam.setFont(new java.awt.Font("Segoe UI", 2, 15)); // NOI18N
        tbLichLam.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Ngày Làm", "Tháng Làm", "Năm Làm", "Ca Làm", "Tên Phòng Ban", "Mã Nhân Sự"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tbLichLam.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tbLichLamAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        tbLichLam.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbLichLamMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tbLichLam);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 190, 1210, 630));

        btnNgayLe.setText("Ngày Lễ");
        btnNgayLe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNgayLeActionPerformed(evt);
            }
        });
        getContentPane().add(btnNgayLe, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 150, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cboCaLamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboCaLamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboCaLamActionPerformed

    private void rdoPhongBanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoPhongBanActionPerformed
        rdoNhanVien.setSelected(false);
    }//GEN-LAST:event_rdoPhongBanActionPerformed

    private void rdoNhanVienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoNhanVienActionPerformed
        rdoPhongBan.setSelected(false);
    }//GEN-LAST:event_rdoNhanVienActionPerformed

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        xuLyPhanCa();
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnTaiLaiLLVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiLLVActionPerformed
        reloadLichLamViec();
    }//GEN-LAST:event_btnTaiLaiLLVActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        xoaLichLamViec();
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        timKiemLichLamViec();
    }//GEN-LAST:event_btnTimActionPerformed

    private void tbLichLamAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tbLichLamAncestorAdded
        fillTableLLV();
    }//GEN-LAST:event_tbLichLamAncestorAdded

    private void tbLichLamMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbLichLamMouseClicked
        int index = tbLichLam.getSelectedRow();
        fillToTableLichLam(index);
    }//GEN-LAST:event_tbLichLamMouseClicked

    private void btnNgayLeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNgayLeActionPerformed
       NgayLe_form nl = new NgayLe_form();
       nl.setVisible(true);
    }//GEN-LAST:event_btnNgayLeActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNgayLe;
    private javax.swing.JButton btnTaiLaiLLV;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboCaLam;
    private javax.swing.JComboBox<String> cboTenPB;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lbLichLam;
    private javax.swing.JRadioButton rdoNhanVien;
    private javax.swing.JRadioButton rdoPhongBan;
    private javax.swing.JTable tbLichLam;
    private javax.swing.JTextField txtNamLam;
    private javax.swing.JTextField txtNgayLam;
    private javax.swing.JTextField txtThangLam;
    // End of variables declaration//GEN-END:variables
}
