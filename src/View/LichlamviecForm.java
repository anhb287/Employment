
package View;

import DAO.PhongBanDAO;
import DAO.lichlamviec;
import JdbcHelper.JdbcHelper;
import Model.quanlylichlamviec;
import java.awt.HeadlessException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.List;
import javax.swing.JOptionPane;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
    import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;



public class LichlamviecForm extends javax.swing.JFrame {
private lichlamviec lichlamviecDAO = new lichlamviec(); // Thêm dòng này ở đầu class
private final HashMap<String, Integer> phongBanMap = new HashMap<>();
private PhongBanDAO phongBanDAO = new PhongBanDAO();
    
    public LichlamviecForm() {
        initComponents();
        setLocationRelativeTo(null);
        loadPhongBanToComboBox();
        loadCaLamToComboBox();
        fillTableLLV();

    }
    public void fillToTableLichLam(int index) {
    if (index >= 0 && index < tbLichLam.getRowCount()) { // Kiểm tra index hợp lệ
        txtNgayLam.setText(String.valueOf(tbLichLam.getValueAt(index, 0))); 
        txtThangLam.setText(String.valueOf(tbLichLam.getValueAt(index, 1))); 
        txtNamLam.setText(String.valueOf(tbLichLam.getValueAt(index, 2))); 
        cboCaLam.setSelectedItem(String.valueOf(tbLichLam.getValueAt(index, 3)));
        cboTenPB.setSelectedItem(String.valueOf(tbLichLam.getValueAt(index, 4)));
    } else {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng trong bảng!", "Thông báo", JOptionPane.WARNING_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Không có lịch làm việc nào!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tải lịch làm việc: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}


     // Load danh sách phòng ban vào ComboBox
     public void loadPhongBanToComboBox() {
         if (cboTenPB == null) {
             JOptionPane.showMessageDialog(this, "Lỗi: cboTenPB chưa được khởi tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
                 JOptionPane.showMessageDialog(this, "Không có phòng ban nào trong database!", "Lỗi", JOptionPane.ERROR_MESSAGE);
             }

         } catch (SQLException e) {
             JOptionPane.showMessageDialog(this, "Lỗi khi tải danh sách phòng ban: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
         }
     }

    // Load danh sách ca làm vào ComboBox
    public void loadCaLamToComboBox() {
        if (cboCaLam == null) {
            JOptionPane.showMessageDialog(this, "Lỗi: cboCaLam chưa được khởi tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(this, "Không có ca làm nào, vui lòng kiểm tra dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải danh sách ca làm: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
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

    private void themLichLamViec(int ngay, int thang, int nam, String caLam, String tenPB, String maNV, boolean phanCaChoNhanVien) {
    if (!kiemTraNgayThangNam(ngay, thang, nam)) {
        JOptionPane.showMessageDialog(this, "Lỗi: Ngày, tháng, năm không hợp lệ!", "Lỗi nhập", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int soNgayTrongThang = laySoNgayTrongThang(thang, nam);
    List<Integer> danhSachChuNhat = new ArrayList<>(); // Danh sách lưu các ngày là Chủ Nhật

    // Định nghĩa câu lệnh SQL dựa vào đối tượng phân ca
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
            calendar.set(nam, thang - 1, i); // Lưu ý: tháng trong Calendar tính từ 0 (0 - 11)

            // Kiểm tra nếu ngày là Chủ Nhật
            if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                danhSachChuNhat.add(i);
                continue; // Bỏ qua những ngày này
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
        }
        sapXepLichLamViec();
        fillTableLLV();

        if (!danhSachChuNhat.isEmpty()) {
            StringBuilder thongBao = new StringBuilder("✅ Phân ca thành công cho phòng ban: " + tenPB);
            thongBao.append("\nNhững ngày không được thêm (Chủ Nhật): ");
            for (Integer ngayChuNhat : danhSachChuNhat) {
                thongBao.append(ngayChuNhat).append(" ");
            }
            JOptionPane.showMessageDialog(this, thongBao.toString(), "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "✅ Phân ca thành công cho phòng ban: " + tenPB, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi khi thêm lịch làm việc!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}


private void suaLichLamViec() {
    int selectedRow = tbLichLam.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng để sửa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    try {
        int ngay = Integer.parseInt(txtNgayLam.getText().trim());
        int thang = Integer.parseInt(txtThangLam.getText().trim());
        int nam = Integer.parseInt(txtNamLam.getText().trim());
        String caLam = (String) cboCaLam.getSelectedItem();
        String tenPhongBan = (String) cboTenPB.getSelectedItem();
        String maNV = "";
        if (rdoNhanVien.isSelected()) {
            maNV = JOptionPane.showInputDialog(this, "Nhập Mã Nhân Viên:", "Nhập dữ liệu", JOptionPane.QUESTION_MESSAGE);
            if (maNV == null || maNV.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã Nhân Viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (rdoNhanVien.isSelected() && maNV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã Nhân Viên khi chọn Phân ca làm cho nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql;
        if (rdoNhanVien.isSelected()) {
            sql = "UPDATE lichlamviec SET TenCaLam = ?, TenPhongBan = ?, MaNhanSu = ? WHERE NgayLam = ? AND ThangLam = ? AND NamLam = ?";
        } else {
            sql = "UPDATE lichlamviec SET TenCaLam = ?, TenPhongBan = ? WHERE NgayLam = ? AND ThangLam = ? AND NamLam = ?";
        }

        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, caLam);
            stmt.setString(2, tenPhongBan);
            stmt.setInt(3, ngay);
            stmt.setInt(4, thang);
            stmt.setInt(5, nam);

            if (rdoNhanVien.isSelected()) {
                stmt.setString(6, maNV);
            }

            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                fillTableLLV();
            } else {
                JOptionPane.showMessageDialog(this, "Không có dòng nào được cập nhật!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            }
        }
    } catch (SQLException | NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

private void xoaLichLamViec() {
    int selectedRow = tbLichLam.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng để xóa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa lịch làm việc này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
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
            JOptionPane.showMessageDialog(this, "Xóa thành công!");
            fillTableLLV();
        } else {
            JOptionPane.showMessageDialog(this, "Không có dòng nào bị xóa!", "Lỗi", JOptionPane.WARNING_MESSAGE);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi khi xóa: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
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
        maNV = JOptionPane.showInputDialog(this, "Nhập Mã Nhân Viên:", "Nhập dữ liệu", JOptionPane.QUESTION_MESSAGE);
        if (maNV == null || maNV.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã Nhân Viên để tìm kiếm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Không tìm thấy lịch làm việc nào!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "✅ Phân ca thành công cho phòng ban: " + tenPB);
            fillTableLLV(); // Cập nhật bảng
        } else {
            JOptionPane.showMessageDialog(this, "⚠️ Không có nhân viên nào trong phòng ban " + tenPB, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        }

    } catch (SQLException ex) {
        ex.printStackTrace(); // In lỗi ra console để debug
        JOptionPane.showMessageDialog(this, "Lỗi khi phân ca cho phòng ban: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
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
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đúng định dạng số cho ngày, tháng, năm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }
    String caLam = (String) cboCaLam.getSelectedItem();
    String tenPhongBan = (String) cboTenPB.getSelectedItem();
    if (tenPhongBan == null || tenPhongBan.trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn phòng ban hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }
    // Xử lý phân ca theo lựa chọn
    if (rdoNhanVien.isSelected()) {
        String maNV = JOptionPane.showInputDialog(this, "Nhập mã nhân viên:");
        if (maNV == null || maNV.trim().isEmpty() || !kiemTraTonTaiMaNV(maNV)) {
            JOptionPane.showMessageDialog(this, "Mã nhân viên không hợp lệ hoặc không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Thêm lịch làm việc cho nhân viên (có mã nhân viên)
        themLichLamViec(ngay, thang, nam, caLam, tenPhongBan, maNV, true);

    } else if (rdoPhongBan.isSelected()) {
        // Phân ca cho phòng ban (không có mã nhân viên)
        phanCaChoPhongBan(ngay, thang, nam, caLam, tenPhongBan);

    } else {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn phương thức phân ca!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
private void reloadLichLamViec() {
    int confirm = JOptionPane.showConfirmDialog(this, "Bạn có muốn làm mới lại dữ liệu lịch làm việc không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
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

            JOptionPane.showMessageDialog(this, "Dữ liệu lịch làm việc đã được làm mới thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải lại dữ liệu lịch làm việc! Vui lòng thử lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        cboCaLam = new javax.swing.JComboBox<>();
        txtNgayLam = new javax.swing.JTextField();
        txtThangLam = new javax.swing.JTextField();
        txtNamLam = new javax.swing.JTextField();
        lbLichLam = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbLichLam = new javax.swing.JTable();
        jLabel18 = new javax.swing.JLabel();
        cboTenPB = new javax.swing.JComboBox<>();
        rdoNhanVien = new javax.swing.JRadioButton();
        rdoPhongBan = new javax.swing.JRadioButton();
        jLabel1 = new javax.swing.JLabel();
        btnTaiLaiLLV = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });

        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });

        btnTim.setText("Tìm Kiếm");
        btnTim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimActionPerformed(evt);
            }
        });

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setText("Ngày làm");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel15.setText("Tháng làm");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel17.setText("Tên ca làm");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel16.setText("Năm làm");

        cboCaLam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chưa có thông tin" }));
        cboCaLam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboCaLamActionPerformed(evt);
            }
        });

        txtNgayLam.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N

        txtThangLam.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N

        txtNamLam.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N

        lbLichLam.setBackground(new java.awt.Color(204, 255, 255));
        lbLichLam.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        lbLichLam.setText("Lịch Làm Việc Trong Tháng ");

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

        jLabel18.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel18.setText("Tên Phòng Ban");

        cboTenPB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chưa có thông tin" }));

        rdoNhanVien.setText("Phân ca làm cho nhân viên ");
        rdoNhanVien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoNhanVienActionPerformed(evt);
            }
        });

        rdoPhongBan.setText("Phân ca làm cho phòng ban");
        rdoPhongBan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoPhongBanActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Chọn Đối Tượng Cần Phân Ca");

        btnTaiLaiLLV.setText("Tải Lại ");
        btnTaiLaiLLV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiLLVActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(232, 232, 232)
                        .addComponent(lbLichLam)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(btnThem)
                                .addGap(167, 167, 167)
                                .addComponent(btnSua))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel14)
                                        .addGap(18, 18, 18)
                                        .addComponent(txtNgayLam, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel15))
                                    .addComponent(jLabel17)
                                    .addComponent(cboCaLam, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(12, 12, 12)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(txtThangLam, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel16)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtNamLam, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel18)
                                    .addComponent(cboTenPB, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(26, 26, 26)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(btnTaiLaiLLV)
                                .addGap(166, 166, 166)
                                .addComponent(btnXoa)
                                .addGap(73, 73, 73)
                                .addComponent(btnTim))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(rdoPhongBan, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                                .addComponent(rdoNhanVien, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbLichLam, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtNgayLam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel14)
                            .addComponent(txtThangLam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel15)
                            .addComponent(txtNamLam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel16))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel17)
                            .addComponent(jLabel18))
                        .addGap(13, 13, 13)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cboCaLam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cboTenPB, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(rdoPhongBan, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(rdoNhanVien))
                        .addGap(30, 30, 30)))
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 324, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem)
                    .addComponent(btnSua)
                    .addComponent(btnXoa)
                    .addComponent(btnTim)
                    .addComponent(btnTaiLaiLLV))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
    xuLyPhanCa();
    }//GEN-LAST:event_btnThemActionPerformed

    private void rdoNhanVienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoNhanVienActionPerformed
        rdoPhongBan.setSelected(false);

    }//GEN-LAST:event_rdoNhanVienActionPerformed

    private void rdoPhongBanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoPhongBanActionPerformed
        rdoNhanVien.setSelected(false);

    }//GEN-LAST:event_rdoPhongBanActionPerformed

    private void tbLichLamAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tbLichLamAncestorAdded
       fillTableLLV();
    }//GEN-LAST:event_tbLichLamAncestorAdded

    private void tbLichLamMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbLichLamMouseClicked
       int index = tbLichLam.getSelectedRow();
        fillToTableLichLam(index);
    }//GEN-LAST:event_tbLichLamMouseClicked

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        suaLichLamViec();
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnTaiLaiLLVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiLLVActionPerformed
        reloadLichLamViec();
    }//GEN-LAST:event_btnTaiLaiLLVActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
       xoaLichLamViec();
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        timKiemLichLamViec();
    }//GEN-LAST:event_btnTimActionPerformed

    private void cboCaLamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboCaLamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboCaLamActionPerformed

    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(LichlamviecForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LichlamviecForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LichlamviecForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LichlamviecForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LichlamviecForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSua;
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
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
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