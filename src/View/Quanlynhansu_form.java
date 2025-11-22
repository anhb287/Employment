
package View;

import JdbcHelper.JdbcHelper;
import java.awt.HeadlessException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import javax.swing.table.DefaultTableModel;
public class Quanlynhansu_form extends javax.swing.JInternalFrame {
    private final HashMap<String, Integer> phongBanMap = new HashMap<>();
        private String userRole;

    public Quanlynhansu_form() {
        initComponents();
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        BasicInternalFrameUI ui = (BasicInternalFrameUI) this.getUI();
        ui.setNorthPane(null);
        fillTableNhanSu();
        loadPhongBanToComboBox();
        loadCaLam();
        loadCaLamToComboBox();
    }
    
    // Constructor nhận vào tham số role
    public Quanlynhansu_form(String role) {
        this(); // Gọi constructor mặc định
        this.userRole = role; // Lưu vai trò người dùng vào biến

        System.out.println("Constructor được gọi với role: " + role);

        // Kiểm tra và ẩn/hiện các nút dựa trên vai trò người dùng
        setUserRole(role);
    }

    // Phương thức này sẽ kiểm tra và ẩn/hiện các nút theo vai trò
    public void setUserRole(String role) {
        if ("nhanvien".equalsIgnoreCase(role)) {
            System.out.println("Ẩn các nút cho nhân viên");
            // Ẩn các nút cho nhân viên
            btnThemnhansu.setVisible(false); // Ẩn nút Thêm
            btnXoanhansu.setVisible(false);  // Ẩn nút Xóa
            btnSuanhansu.setVisible(false);  // Ẩn nút Sửa
            btnLammoinhansu.setVisible(false); // Ẩn nút Làm mới nếu cần
        } else if ("admin".equalsIgnoreCase(role)) {
            System.out.println("Hiện các nút cho admin");
            // Hiển thị tất cả các nút cho admin
            btnThemnhansu.setVisible(true);  // Hiển thị nút Thêm
            btnXoanhansu.setVisible(true);   // Hiển thị nút Xóa
            btnSuanhansu.setVisible(true);   // Hiển thị nút Sửa
            btnLammoinhansu.setVisible(true); // Hiển thị nút Làm mới nếu cần
        } else {
            System.out.println("Role không xác định, ẩn các nút mặc định");
            // Nếu không phải admin hay nhân viên, ẩn tất cả các nút
            btnThemnhansu.setVisible(false);
            btnXoanhansu.setVisible(false);
            btnSuanhansu.setVisible(false);
            btnLammoinhansu.setVisible(false);
        }
    }







    
      //  Load toàn bộ phòng ban vào ComboBox
    private void loadPhongBanToComboBox() {
        if (cbxPhongban == null) {
            System.out.println("cbxPhongban is NULL");
            JOptionPane.showMessageDialog(null, "Lỗi: cbxPhongban chưa được khởi tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        cbxPhongban.removeAllItems();
        try {
            try (Connection conn = JdbcHelper.getConnection()) {
                String sql = "SELECT MaPhongBan, TenPhongBan FROM phongban";
                try (PreparedStatement pstm = conn.prepareStatement(sql); ResultSet rs = pstm.executeQuery()) {
                    
                    cbxPhongban.removeAllItems(); // Xóa dữ liệu cũ
                    phongBanMap.clear(); // Xóa dữ liệu cũ trong HashMap
                    
                    while (rs.next()) {
                        int maPhongBan = rs.getInt("MaPhongBan");
                        String tenPhongBan = rs.getString("TenPhongBan");
                        
                        cbxPhongban.addItem(tenPhongBan); // Thêm tên vào ComboBox
                        phongBanMap.put(tenPhongBan, maPhongBan); // Lưu vào HashMap
                    }
                    
                    // Kiểm tra nếu không có dữ liệu trong HashMap (tức là không có phòng ban nào được tải)
                    if (phongBanMap.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Không có phòng ban nào được tải, vui lòng kiểm tra dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    }
                    
                }
            }
        } catch (HeadlessException | SQLException e) { // In lỗi chi tiết ra console
            // In lỗi chi tiết ra console
            JOptionPane.showMessageDialog(null, "Lỗi khi tải danh sách phòng ban: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }

    }
    // Lấy mã phòng ban từ tên phòng ban
    public int getMaPhongBan(String tenPhongBan) {
        if (phongBanMap.containsKey(tenPhongBan.trim())) {
            return phongBanMap.get(tenPhongBan.trim());
        } else {
            JOptionPane.showMessageDialog(null, "Không tìm thấy phòng ban!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }
// Fill dữ liệu vào bảng Nhân Sự, giữ nguyên dòng được chọn
    private void fillTableNhanSu() {
    // Lưu lại dòng đang được chọn
    int selectedRow = tblNhanSu.getSelectedRow();
String selectedMaNhanSu = selectedRow != -1 ? tblNhanSu.getValueAt(selectedRow, 0).toString() : null;

if (selectedMaNhanSu != null) {
    for (int i = 0; i < tblNhanSu.getRowCount(); i++) {
        if (tblNhanSu.getValueAt(i, 0).toString().equals(selectedMaNhanSu)) {
            tblNhanSu.setRowSelectionInterval(i, i);
            break;
        }
    }
}

    // Khai báo tên cột cho bảng, thêm STT
    String[] columnNames = {
       "Mã Nhân Sự", "Tên Nhân Sự", "Ngày Sinh", "Số Điện Thoại", "Email", "Địa Chỉ", 
        "Mã Phòng Ban", "Lương Cơ Bản", "Chức Vụ", "Tên Ca Làm", "Người Phụ Thuộc", "Giới Tính"
    };

    // Tắt sắp xếp tự động để tránh thay đổi thứ tự
    tblNhanSu.setAutoCreateRowSorter(false);

    // Tạo DefaultTableModel và thiết lập bảng
    DefaultTableModel model = new DefaultTableModel(null, columnNames);
    tblNhanSu.setModel(model);

    // Xóa dữ liệu cũ trong bảng
    model.setRowCount(0);

    // Truy vấn SQL lấy đầy đủ thông tin từ bảng NhanSu
    String sql = "SELECT ns.MaNhanSu, ns.TenNhanSu, ns.NgaySinh, ns.GioiTinh, ns.SoDienThoai, ns.Email, " +
                 "ns.DiaChi, pb.MaPhongBan, ns.LuongCoBan, ns.ChucVu, ns.TenCaLam, ns.NguoiPhuThuoc " +
                 "FROM NhanSu ns " +
                 "JOIN PhongBan pb ON ns.MaPhongBan = pb.MaPhongBan " +
                 "ORDER BY ns.MaNhanSu ASC";

    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement pstm = conn.prepareStatement(sql);
         ResultSet rs = pstm.executeQuery()) {

        while (rs.next()) {
            Object[] rowData = {
                rs.getString("MaNhanSu"),
                rs.getString("TenNhanSu"),
                rs.getDate("NgaySinh"),
                rs.getString("SoDienThoai"),
                rs.getString("Email"),
                rs.getString("DiaChi"),
                rs.getString("MaPhongBan"),
                String.format("%,d", rs.getLong("LuongCoBan")),
                rs.getString("ChucVu"),
                rs.getString("TenCaLam"),
                rs.getString("NguoiPhuThuoc"),
                rs.getString("GioiTinh")
            };
            model.addRow(rowData);
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(null, "Lỗi khi tải dữ liệu nhân sự!\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    // Chọn lại dòng trước khi cập nhật nếu vẫn tồn tại
    if (selectedMaNhanSu != null) {
        for (int i = 0; i < tblNhanSu.getRowCount(); i++) {
            if (tblNhanSu.getValueAt(i, 1).toString().equals(selectedMaNhanSu)) { // Cột 1 = MaNhanSu
                tblNhanSu.setRowSelectionInterval(i, i);
                break;
            }
        }
    }
}

// Load du lieu ca lam
  private void loadCaLam() {
    String sql = "SELECT DISTINCT TenCaLam FROM NhanSu"; // Hoặc bảng chứa thông tin ca làm
    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement pstm = conn.prepareStatement(sql);
         ResultSet rs = pstm.executeQuery()) {
        
        while (rs.next()) {
            cbxCalam.addItem(rs.getString("TenCaLam"));
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(null, "Lỗi khi tải ca làm!\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}


private void fillToTableNhanSu(int index) {
    if (index != -1) {
        txtManhansu.setText(tblNhanSu.getValueAt(index, 0).toString());
        txtTennhansu.setText(tblNhanSu.getValueAt(index, 1).toString());

        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd").parse(tblNhanSu.getValueAt(index, 2).toString());
            DateNgaysinh.setDate(date);
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }

        txtSodienthoai.setText(tblNhanSu.getValueAt(index, 3).toString());
        txtEmail1.setText(tblNhanSu.getValueAt(index, 4).toString());
        txtDiachi.setText(tblNhanSu.getValueAt(index, 5).toString());

        cbxPhongban.setSelectedItem(tblNhanSu.getValueAt(index, 6).toString());

        String luong = tblNhanSu.getValueAt(index, 7).toString().replace(",", "").trim();
        txtLuongcoban.setText(luong);

        txtChucvu.setText(tblNhanSu.getValueAt(index, 8).toString());
        cbxCalam.setSelectedItem(tblNhanSu.getValueAt(index, 9).toString());
        txtNguoiphuthuoc.setText(tblNhanSu.getValueAt(index, 10).toString());
        cbxGioiTinh.setSelectedItem(tblNhanSu.getValueAt(index, 11).toString());
    }
}

private void TimKiemNhanSu() {
    String tuKhoa = txtManhansu.getText().trim();
    if (tuKhoa.isEmpty()) {
        JOptionPane.showMessageDialog(null, "Vui lòng nhập Mã nhân sự để tìm kiếm!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        return;
    }

    tuKhoa = "%" + tuKhoa + "%";  // Tìm gần đúng

    Object selectedPhongBan = cbxPhongban.getSelectedItem();
    String maPhongBanStr = (selectedPhongBan != null) ? selectedPhongBan.toString() : "";
    boolean locTheoPhongBan = maPhongBanStr.matches("\\d+");

    StringBuilder sql = new StringBuilder("SELECT * FROM NhanSu WHERE MaNhanSu LIKE ?");

    if (locTheoPhongBan) {
        sql.append(" AND MaPhongBan = ?");
    }

    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement pst = conn.prepareStatement(sql.toString())) {

        pst.setString(1, tuKhoa);
        if (locTheoPhongBan) {
            pst.setInt(2, Integer.parseInt(maPhongBanStr));
        }

        System.out.println("SQL Query: " + pst.toString());

        try (ResultSet rs = pst.executeQuery()) {
            DefaultTableModel model = (DefaultTableModel) tblNhanSu.getModel();
            model.setRowCount(0); // Xóa dữ liệu cũ

            if (!rs.isBeforeFirst()) {
                JOptionPane.showMessageDialog(null, "Không tìm thấy nhân sự nào phù hợp!", "Kết quả", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            while (rs.next()) {
                Object[] rowData = {
                    rs.getString("MaNhanSu"),
                    rs.getString("TenNhanSu"),
                    rs.getDate("NgaySinh"),
                    rs.getString("GioiTinh"),
                    rs.getString("SoDienThoai"),
                    rs.getString("Email"),
                    rs.getString("DiaChi"),
                    rs.getInt("MaPhongBan"),
                    rs.getBigDecimal("LuongCoBan"),
                    rs.getString("ChucVu"),
                    rs.getString("TenCaLam"),
                    rs.getInt("NguoiPhuThuoc")
                };
                model.addRow(rowData);
            }
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(null, "Lỗi khi tìm kiếm nhân sự: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}


// Phương thức để hiển thị thông báo lỗi
public void showErrorMessage(String message) {
    JOptionPane.showMessageDialog(null, message, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
} 
    private void ThemNhanSu() throws SQLException {
        // Lấy mã nhân sự
        String MaNhanSu = txtManhansu.getText().trim().replaceAll("\\s+", "");
        if (MaNhanSu.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập mã nhân sự.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (checkNhanSuExists(MaNhanSu)) {
            JOptionPane.showMessageDialog(null, "Mã nhân sự đã tồn tại trong hệ thống. Vui lòng nhập mã khác.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Lấy tên nhân sự
        String TenNhanSu = txtTennhansu.getText().trim();

    // Kiểm tra nếu tên nhân sự rỗng
    if (TenNhanSu.isEmpty()) {
        showErrorMessage("Vui lòng nhập tên nhân sự.");
        return;
    }

    // Kiểm tra nếu tên nhân sự có độ dài tối thiểu (tuỳ chọn)
    if (TenNhanSu.length() < 3) {
        showErrorMessage("Tên nhân sự phải có ít nhất 3 ký tự.");
        return;
    }

        String gioiTinh = cbxGioiTinh.getSelectedItem().toString();

        java.util.Date utilDate = DateNgaysinh.getDate();
        if (utilDate == null || utilDate.after(new Date())) {
            JOptionPane.showMessageDialog(null, "Ngày sinh không hợp lệ. Vui lòng chọn lại.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        java.sql.Date ngaySinh = new java.sql.Date(utilDate.getTime());

        String soDienThoai = txtSodienthoai.getText().trim();
        if (!soDienThoai.matches("^0[0-9]{9,10}$")) {
            JOptionPane.showMessageDialog(null, "Số điện thoại không đúng định dạng. Vui lòng kiểm tra lại.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String email = txtEmail1.getText().trim();
        if (!email.matches("^[a-zA-Z0-9][a-zA-Z0-9._%+-]*@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            JOptionPane.showMessageDialog(null, "Địa chỉ email không hợp lệ. Vui lòng nhập đúng định dạng.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String diaChi = txtDiachi.getText().trim();
        if (diaChi.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập địa chỉ của nhân sự.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int maPhongBan = getMaPhongBan(cbxPhongban.getSelectedItem().toString());
        String chucVu = txtChucvu.getText().trim();
        String caLam = cbxCalam.getSelectedItem().toString();
        String nguoiPhuThuoc = txtNguoiphuthuoc.getText().trim();

        BigDecimal luongCoBan;
        try {
            String input = txtLuongcoban.getText().trim().replace(".", "").replace(",", "");
            luongCoBan = new BigDecimal(input);

            if (luongCoBan.compareTo(new BigDecimal("10000000")) >= 0) {
                JOptionPane.showMessageDialog(null, "Lương cơ bản vượt quá giới hạn cho phép.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Lương cơ bản không hợp lệ. Vui lòng nhập số hợp lệ nhỏ hơn 10.000.000.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // SQL thêm mới
        String sql = "INSERT INTO NhanSu (MaNhanSu, TenNhanSu, NgaySinh, GioiTinh, SoDienThoai, Email, DiaChi, MaPhongBan, LuongCoBan, ChucVu, TenCaLam, NguoiPhuThuoc) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, MaNhanSu);
            pstmt.setString(2, TenNhanSu);
            pstmt.setDate(3, ngaySinh);
            pstmt.setString(4, gioiTinh);
            pstmt.setString(5, soDienThoai);
            pstmt.setString(6, email);
            pstmt.setString(7, diaChi);
            pstmt.setInt(8, maPhongBan);
            pstmt.setBigDecimal(9, luongCoBan);
            pstmt.setString(10, chucVu);
            pstmt.setString(11, caLam);
            pstmt.setString(12, nguoiPhuThuoc);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                fillTableNhanSu();
                SwingUtilities.invokeLater(() -> highlightRowByThem(MaNhanSu));
                JOptionPane.showMessageDialog(null, "Đã thêm nhân sự thành công.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Không thể thêm nhân sự. Vui lòng thử lại.", "Thất bại", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Đã xảy ra lỗi khi thêm nhân sự:\n" + ex.getMessage(), "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }


    
// Highlight thêm nhân sự thành công
private void highlightRowByThem(String maNhanSu) {
    boolean found = false;

    for (int i = 0; i < tblNhanSu.getRowCount(); i++) {
        String maNSInTable = String.valueOf(tblNhanSu.getValueAt(i, 0)).trim(); // Chuyển dữ liệu về String

        System.out.println("Debug: " + maNSInTable + " vs " + maNhanSu); // Kiểm tra dữ liệu đầu vào

        if (maNSInTable.equalsIgnoreCase(maNhanSu.trim())) { // So sánh mã nhân sự
            tblNhanSu.setRowSelectionInterval(i, i); // Chọn dòng
            tblNhanSu.scrollRectToVisible(tblNhanSu.getCellRect(i, 0, true)); // Cuộn tới dòng
            found = true;
            break;
        }
    }

    if (!found) {
        JOptionPane.showMessageDialog(null, "Không tìm thấy mã nhân sự: " + maNhanSu);
    }

    tblNhanSu.repaint(); // Cập nhật giao diện
    tblNhanSu.requestFocus(); // Đảm bảo bảng nhận focus
}

 // kiểm tra mã nhân sự có tồn tại chưa
 private boolean checkNhanSuExists(String MaNhanSu) throws SQLException {
    String sql = "SELECT COUNT(*) FROM NhanSu WHERE MaNhanSu = ?";
    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, MaNhanSu);
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0; // Nếu COUNT > 0 tức là đã tồn tại
            }
        }
    }
    return false;
}

    private void XoaNhanSu() {
      int selectedRow = tblNhanSu.getSelectedRow();

      // Kiểm tra có chọn dòng nào chưa
      if (selectedRow == -1) {
          JOptionPane.showMessageDialog(null,
              "Vui lòng chọn một nhân sự trong danh sách để thực hiện thao tác xóa.",
              "Chưa chọn nhân sự",
              JOptionPane.WARNING_MESSAGE);
          return;
      }

      // Lấy mã nhân sự từ dòng được chọn
      String maNhanSu = tblNhanSu.getValueAt(selectedRow, 0).toString().trim();
      System.out.println("Mã nhân sự cần xóa: " + maNhanSu); // debug

      // Xác nhận xóa
      int confirm = JOptionPane.showConfirmDialog(null,
          "Bạn có chắc chắn muốn xóa nhân sự với mã \"" + maNhanSu + "\"?\nThao tác này không thể hoàn tác.",
          "Xác nhận xóa nhân sự",
          JOptionPane.YES_NO_OPTION);

      if (confirm != JOptionPane.YES_OPTION) {
          return;
      }

      try (Connection conn = JdbcHelper.getConnection();
           PreparedStatement pstmt = conn.prepareStatement("DELETE FROM nhansu WHERE MaNhanSu = ?")) {

          pstmt.setString(1, maNhanSu);
          int rowsAffected = pstmt.executeUpdate();

          if (rowsAffected > 0) {
              // Xóa khỏi bảng hiển thị
              ((DefaultTableModel) tblNhanSu.getModel()).removeRow(selectedRow);
              fillTableNhanSu();
              JOptionPane.showMessageDialog(null,
                  "Nhân sự đã được xóa thành công khỏi hệ thống.",
                  "Xóa thành công",
                  JOptionPane.INFORMATION_MESSAGE);
          } else {
              JOptionPane.showMessageDialog(null,
                  "Không tìm thấy nhân sự để xóa. Có thể mã không đúng hoặc đã bị xóa trước đó.",
                  "Không tìm thấy dữ liệu",
                  JOptionPane.ERROR_MESSAGE);
          }

      } catch (SQLException e) {
          // Kiểm tra lỗi ràng buộc (khóa ngoại)
          if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
              JOptionPane.showMessageDialog(null,
                  "Không thể xóa nhân sự vì có liên quan đến dữ liệu khác trong hệ thống (ví dụ: hợp đồng, chấm công...).",
                  "Lỗi ràng buộc dữ liệu",
                  JOptionPane.ERROR_MESSAGE);
          } else {
              JOptionPane.showMessageDialog(null,
                  "Đã xảy ra lỗi khi xóa nhân sự: " + e.getMessage(),
                  "Lỗi hệ thống",
                  JOptionPane.ERROR_MESSAGE);
          }
      }
  }

private void CapNhatNhanSu() {
    int selectedRow = tblNhanSu.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(null, "Vui lòng chọn một nhân sự để cập nhật!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Do đã bỏ cột STT, MaNhanSu bây giờ là cột 0
    String maNhanSu = tblNhanSu.getValueAt(selectedRow, 0).toString().trim();

    // Lấy dữ liệu từ form
    String ten = txtTennhansu.getText().trim();
    String sdt = txtSodienthoai.getText().trim();
    String email = txtEmail1.getText().trim();
    String diaChi = txtDiachi.getText().trim();
    String chucVu = txtChucvu.getText().trim();
    String caLam = cbxCalam.getSelectedItem().toString().trim();
    String gioiTinh = cbxGioiTinh.getSelectedItem().toString().trim();
    String phongBan = cbxPhongban.getSelectedItem().toString().trim();

    if (ten.isEmpty() || sdt.isEmpty() || email.isEmpty() || diaChi.isEmpty() || chucVu.isEmpty() || caLam.isEmpty() || phongBan.isEmpty()) {
        JOptionPane.showMessageDialog(null, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    java.util.Date utilDate = DateNgaysinh.getDate();
    if (utilDate == null || utilDate.after(new Date())) {
        JOptionPane.showMessageDialog(null, "Ngày sinh không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }
    java.sql.Date ngaySinh = new java.sql.Date(utilDate.getTime());

    BigDecimal luong;
    try {
        String luongStr = txtLuongcoban.getText().replace(",", "").trim();
        luong = new BigDecimal(luongStr);
        if (luong.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(null, "Lương cơ bản phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(null, "Lương cơ bản không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int npt;
    try {
        npt = Integer.parseInt(txtNguoiphuthuoc.getText().trim());
        if (npt < 0) {
            JOptionPane.showMessageDialog(null, "Số người phụ thuộc không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(null, "Số người phụ thuộc phải là số nguyên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int maPB = getMaPhongBan(phongBan);
    if (maPB == -1) return;

    int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc muốn cập nhật nhân sự này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) return;

    String sql = "UPDATE NhanSu SET TenNhanSu=?, NgaySinh=?, GioiTinh=?, SoDienThoai=?, Email=?, DiaChi=?, LuongCoBan=?, ChucVu=?, TenCaLam=?, NguoiPhuThuoc=?, MaPhongBan=? WHERE MaNhanSu=?";
    try (Connection conn = JdbcHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, ten);
        ps.setDate(2, ngaySinh);
        ps.setString(3, gioiTinh);
        ps.setString(4, sdt);
        ps.setString(5, email);
        ps.setString(6, diaChi);
        ps.setBigDecimal(7, luong);
        ps.setString(8, chucVu);
        ps.setString(9, caLam);
        ps.setInt(10, npt);
        ps.setInt(11, maPB);
        ps.setString(12, maNhanSu);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            fillTableNhanSu(); // Load lại bảng
            JOptionPane.showMessageDialog(null, "Cập nhật thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            
        } else {
            JOptionPane.showMessageDialog(null, "Không tìm thấy nhân sự để cập nhật!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Lỗi khi cập nhật: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}



 // Load danh sách ca làm vào ComboBox
    public void loadCaLamToComboBox() {
        if (cbxCalam == null) {
            JOptionPane.showMessageDialog(null, "Lỗi: cboCaLam chưa được khởi tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        cbxCalam.removeAllItems();

        String sql = "SELECT TenCaLam FROM calam";

        try (Connection conn = JdbcHelper.getConnection();
             PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {
                cbxCalam.addItem(rs.getString("TenCaLam"));
            }

            if (cbxCalam.getItemCount() == 0) {
                JOptionPane.showMessageDialog(null, "Không có ca làm nào, vui lòng kiểm tra dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi tải danh sách ca làm: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


 private void clearForm() {
    txtManhansu.setText("");       // Xóa mã nhân sự
    txtTennhansu.setText("");      // Xóa tên nhân sự
    txtSodienthoai.setText("");    // Xóa số điện thoại
    txtEmail1.setText("");          // Xóa email
    txtLuongcoban.setText("");     // Xóa lương cơ bản
    txtDiachi.setText("");         // Xóa địa chỉ
    txtNguoiphuthuoc.setText("");  // Xóa người phụ thuộc
    DateNgaysinh.setDate(null);    // Xóa ngày sinh
    txtChucvu.setText("");   // Reset chức vụ về mặc định
    cbxPhongban.setSelectedIndex(0); // Reset phòng ban về mặc định
    cbxCalam.setSelectedIndex(0);    // Reset ca làm về mặc định
    // ✅ Xóa lựa chọn của nhóm giới tính
    cbxGioiTinh.setToolTipText("");
    
    JOptionPane.showMessageDialog(null, "Bạn đã làm mới form thành công ");
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        txtSodienthoai = new javax.swing.JTextField();
        txtNguoiphuthuoc = new javax.swing.JTextField();
        txtManhansu = new javax.swing.JTextField();
        txtTennhansu = new javax.swing.JTextField();
        txtEmail1 = new javax.swing.JTextField();
        cbxPhongban = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        DateNgaysinh = new com.toedter.calendar.JDateChooser();
        txtDiachi = new javax.swing.JTextField();
        txtLuongcoban = new javax.swing.JTextField();
        btnTimkiemnhansu = new javax.swing.JButton();
        btnLammoinhansu = new javax.swing.JButton();
        btnXoanhansu = new javax.swing.JButton();
        btnSuanhansu = new javax.swing.JButton();
        btnThemnhansu = new javax.swing.JButton();
        jScrollPane6 = new javax.swing.JScrollPane();
        tblNhanSu = new javax.swing.JTable();
        jLabel11 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        txtChucvu = new javax.swing.JTextField();
        cbxGioiTinh = new javax.swing.JComboBox<>();
        cbxCalam = new javax.swing.JComboBox<>();

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(1978, 870));

        jLabel30.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel30.setText("Mã nhân sự");

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel31.setText("Quản lý Nhân Viên");
        jLabel31.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jLabel31.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Tên nhân sự");

        jLabel29.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel29.setText("Email");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel15.setText("Tên phòng ban");

        jLabel28.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel28.setText("Số điện thoại");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel12.setText("Người phụ thuộc");

        txtTennhansu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTennhansuActionPerformed(evt);
            }
        });

        cbxPhongban.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "...", " " }));
        cbxPhongban.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbxPhongbanActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Ngày sinh");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel16.setText("Địa chỉ");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setText("Lương cơ bản");

        btnTimkiemnhansu.setText("Tìm Kiếm");
        btnTimkiemnhansu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimkiemnhansuActionPerformed(evt);
            }
        });

        btnLammoinhansu.setText("Làm Mới");
        btnLammoinhansu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLammoinhansuActionPerformed(evt);
            }
        });

        btnXoanhansu.setText("Xóa");
        btnXoanhansu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoanhansuActionPerformed(evt);
            }
        });

        btnSuanhansu.setText("Sửa");
        btnSuanhansu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuanhansuActionPerformed(evt);
            }
        });

        btnThemnhansu.setText("Thêm");
        btnThemnhansu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemnhansuActionPerformed(evt);
            }
        });

        tblNhanSu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã nhân sự", "Tên nhân sự", "Ngày sinh", "Giới tính", "Số Điện Thoại ", "Email", "Địa chỉ", "Lương cơ bản", "Chức vụ", "Ca làm", "Người phụ thuộc", "Phòng ban"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblNhanSu.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tblNhanSuAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
                tblNhanSuAncestorRemoved(evt);
            }
        });
        tblNhanSu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblNhanSuMouseClicked(evt);
            }
        });
        jScrollPane6.setViewportView(tblNhanSu);

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("Chức vụ");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("Giới tính");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel14.setText("Ca làm");

        cbxGioiTinh.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        cbxGioiTinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nam", "Nữ" }));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(342, 961, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel14)
                                .addGap(47, 47, 47)
                                .addComponent(cbxCalam, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel9)
                                    .addComponent(jLabel11))
                                .addGap(35, 35, 35)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtChucvu, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cbxGioiTinh, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(732, 732, 732))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTimkiemnhansu)
                        .addGap(39, 39, 39)
                        .addComponent(btnThemnhansu)
                        .addGap(47, 47, 47)
                        .addComponent(btnSuanhansu, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(58, 58, 58)
                        .addComponent(btnXoanhansu)
                        .addGap(58, 58, 58)
                        .addComponent(btnLammoinhansu)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addGap(516, 516, 516)
                            .addComponent(jLabel31))
                        .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 1251, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(layout.createSequentialGroup()
                                    .addGap(121, 121, 121)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(txtManhansu, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addComponent(jLabel7)
                                            .addGap(270, 270, 270))
                                        .addGroup(layout.createSequentialGroup()
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                .addComponent(txtNguoiphuthuoc, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(txtSodienthoai, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGap(18, 18, 18)
                                            .addComponent(jLabel29)
                                            .addGap(317, 317, 317))))
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                            .addComponent(jLabel12)
                                            .addGap(144, 144, 144)
                                            .addComponent(jLabel15)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(cbxPhongban, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(txtTennhansu, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(jLabel28)
                                                .addGap(277, 277, 277)
                                                .addComponent(txtEmail1, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                    .addGap(27, 27, 27)))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel10)
                                        .addComponent(jLabel16))
                                    .addGap(30, 30, 30)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(DateNgaysinh, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtDiachi, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel13)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtLuongcoban))))
                        .addGroup(layout.createSequentialGroup()
                            .addGap(4, 4, 4)
                            .addComponent(jLabel30)))
                    .addContainerGap(699, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(70, 70, 70)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel11)
                    .addComponent(txtChucvu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(cbxGioiTinh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(cbxCalam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnThemnhansu)
                        .addComponent(btnXoanhansu)
                        .addComponent(btnSuanhansu)
                        .addComponent(btnLammoinhansu))
                    .addComponent(btnTimkiemnhansu))
                .addContainerGap(630, Short.MAX_VALUE))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel31)
                    .addGap(30, 30, 30)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(DateNgaysinh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel10)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel30)
                            .addComponent(txtManhansu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTennhansu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7)))
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel28)
                            .addComponent(jLabel29)
                            .addComponent(txtSodienthoai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtDiachi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel16)
                            .addComponent(txtEmail1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGap(8, 8, 8)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtNguoiphuthuoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel12))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel15)
                            .addComponent(cbxPhongban, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtLuongcoban, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel13)))
                    .addGap(71, 71, 71)
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 576, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(44, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTennhansuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTennhansuActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTennhansuActionPerformed

    private void cbxPhongbanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxPhongbanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxPhongbanActionPerformed

    private void btnTimkiemnhansuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimkiemnhansuActionPerformed
        TimKiemNhanSu();
    }//GEN-LAST:event_btnTimkiemnhansuActionPerformed

    private void btnLammoinhansuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLammoinhansuActionPerformed
        clearForm();
    }//GEN-LAST:event_btnLammoinhansuActionPerformed

    private void btnXoanhansuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoanhansuActionPerformed
        XoaNhanSu();
    }//GEN-LAST:event_btnXoanhansuActionPerformed

    private void btnSuanhansuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuanhansuActionPerformed
        CapNhatNhanSu();
    }//GEN-LAST:event_btnSuanhansuActionPerformed

    private void btnThemnhansuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemnhansuActionPerformed
        try {
            ThemNhanSu();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi thêm nhân sự: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnThemnhansuActionPerformed

    private void tblNhanSuAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblNhanSuAncestorAdded
        fillTableNhanSu();
    }//GEN-LAST:event_tblNhanSuAncestorAdded

    private void tblNhanSuAncestorRemoved(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblNhanSuAncestorRemoved

    }//GEN-LAST:event_tblNhanSuAncestorRemoved

    private void tblNhanSuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblNhanSuMouseClicked
        int index = tblNhanSu.getSelectedRow();
        fillToTableNhanSu(index);
    }//GEN-LAST:event_tblNhanSuMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser DateNgaysinh;
    private javax.swing.JButton btnLammoinhansu;
    private javax.swing.JButton btnSuanhansu;
    private javax.swing.JButton btnThemnhansu;
    private javax.swing.JButton btnTimkiemnhansu;
    private javax.swing.JButton btnXoanhansu;
    private javax.swing.JComboBox<String> cbxCalam;
    private javax.swing.JComboBox<String> cbxGioiTinh;
    private javax.swing.JComboBox<String> cbxPhongban;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JTable tblNhanSu;
    private javax.swing.JTextField txtChucvu;
    private javax.swing.JTextField txtDiachi;
    private javax.swing.JTextField txtEmail1;
    private javax.swing.JTextField txtLuongcoban;
    private javax.swing.JTextField txtManhansu;
    private javax.swing.JTextField txtNguoiphuthuoc;
    private javax.swing.JTextField txtSodienthoai;
    private javax.swing.JTextField txtTennhansu;
    // End of variables declaration//GEN-END:variables
}

