package View;

import JdbcHelper.JdbcHelper;
import java.time.LocalDate;
import java.sql.Timestamp;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Time;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import javax.swing.table.DefaultTableModel;



public class Tangca_Form extends javax.swing.JInternalFrame {
    private final HashMap<String, Integer> phongBanMap = new HashMap<>();
    public Tangca_Form() {
        initComponents();
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        BasicInternalFrameUI ui = (BasicInternalFrameUI) this.getUI();
        ui.setNorthPane(null);
        fillTableTangCa();
        
    }

    private boolean isValidTime(String time) {
        return Pattern.matches("([01]\\d|2[0-3]):[0-5]\\d", time);
    }
             
        
        private void fillTableTangCa() {
    DefaultTableModel model = (DefaultTableModel) tblTangCa.getModel();
    model.setRowCount(0); // Xóa dữ liệu cũ

    //  Xóa MaTangCa khỏi câu SQL
    String sql = "SELECT MaNhanSu, NgayTangCa, GioBatDau, GioKetThuc, TongGioTangCa FROM tangca";

    try {
        Connection conn = JdbcHelper.getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rs = pstm.executeQuery();

        while (rs.next()) {
            Object[] rowData = {
                rs.getString("MaNhanSu"),
                rs.getDate("NgayTangCa"),
                rs.getTime("GioBatDau"),
                rs.getTime("GioKetThuc"),
                rs.getString("TongGioTangCa") // Nếu kiểu dữ liệu là số thực
            };
            model.addRow(rowData);
        }

        rs.close();
        pstm.close();
        conn.close();

        // Chọn dòng đầu tiên nếu có dữ liệu
        if (tblTangCa.getRowCount() > 0) {
            tblTangCa.setRowSelectionInterval(0, 0);
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(null, "Lỗi khi tải dữ liệu tăng ca!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

        public void FillToTableTangCa(int index) {
    if (index != -1) { // Kiểm tra xem có dòng nào được chọn không
        // Cập nhật lại chỉ mục cột (do MaTangCa đã bị xóa)
        txtMaNhanSuTangCa.setText(tblTangCa.getValueAt(index, 0).toString()); 

        // Chuyển đổi ngày từ bảng sang JDateChooser
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // Định dạng ngày trong bảng
            Date ngayTangCa = sdf.parse(tblTangCa.getValueAt(index, 1).toString());
            DateNgayTangCa.setDate(ngayTangCa);

            // Chuyển đổi giờ từ bảng sang JTextField
            txtGioBatDauTangCa.setText(tblTangCa.getValueAt(index, 2).toString());
            txtGioKetThucTangCa.setText(tblTangCa.getValueAt(index, 3).toString());

        } catch (ParseException ex) {
            Logger.getLogger(QuanLyTangCa.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(null, "Lỗi chuyển đổi ngày hoặc giờ tăng ca!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}


  private void themTangCa() {
    try {
        Connection conn = JdbcHelper.getConnection();

        int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc chắn muốn thêm ngày tăng ca?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Lấy dữ liệu từ giao diện
        String maNhanSuStr = txtMaNhanSuTangCa.getText().trim();
        Date ngayTangCa = DateNgayTangCa.getDate();
        String gioBatDau = txtGioBatDauTangCa.getText().trim();
        String gioKetThuc = txtGioKetThucTangCa.getText().trim();

        if (maNhanSuStr.isEmpty() || ngayTangCa == null || gioBatDau.isEmpty() || gioKetThuc.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Chuẩn hóa giờ phút
        gioBatDau = gioBatDau.split(":").length >= 2 ? gioBatDau.substring(0, 5) : gioBatDau;
        gioKetThuc = gioKetThuc.split(":").length >= 2 ? gioKetThuc.substring(0, 5) : gioKetThuc;

        if (!isValidTime(gioBatDau) || !isValidTime(gioKetThuc)) {
            JOptionPane.showMessageDialog(null, "Giờ bắt đầu và kết thúc phải theo định dạng HH:mm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        java.sql.Date sqlNgayTangCa = new java.sql.Date(ngayTangCa.getTime());

        // Kiểm tra nhân sự
        String checkNhanSuSQL = "SELECT COUNT(*) FROM nhansu WHERE MaNhanSu = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkNhanSuSQL)) {
            checkStmt.setString(1, maNhanSuStr);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                JOptionPane.showMessageDialog(null, "Mã nhân sự không tồn tại trong hệ thống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Kiểm tra trùng ngày tăng ca
        String checkSql = "SELECT COUNT(*) FROM tangca WHERE MaNhanSu = ? AND NgayTangCa = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, maNhanSuStr);
            checkStmt.setDate(2, sqlNgayTangCa);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            if (count > 0) {
                JOptionPane.showMessageDialog(null, "Nhân sự này đã có ngày tăng ca trong dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Tính toán thời gian tăng ca
        LocalTime batDau = LocalTime.parse(gioBatDau);
        LocalTime ketThuc = LocalTime.parse(gioKetThuc);

        if (ketThuc.isBefore(batDau) || ketThuc.equals(batDau)) {
            JOptionPane.showMessageDialog(null, "Giờ kết thúc phải lớn hơn giờ bắt đầu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Duration duration = Duration.between(batDau, ketThuc);
        long totalMinutes = duration.toMinutes();
        int totalHours = (int) totalMinutes / 60;
        int remainingMinutes = (int) totalMinutes % 60;

        // Ghép giờ tổng vào ngày để tạo Timestamp
        LocalDateTime tongGioTangCaLDT = sqlNgayTangCa.toLocalDate().atTime(totalHours, remainingMinutes);
        Timestamp tongGioTangCaTimestamp = Timestamp.valueOf(tongGioTangCaLDT);

        // Chuyển đổi sang kiểu SQL phù hợp
        Time gioBatDauTime = Time.valueOf(batDau);
        Time gioKetThucTime = Time.valueOf(ketThuc);

        // Thêm vào CSDL
        String sql = "INSERT INTO tangca (MaNhanSu, NgayTangCa, GioBatDau, GioKetThuc, TongGioTangCa) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, maNhanSuStr);
            pstm.setDate(2, sqlNgayTangCa);
            pstm.setTime(3, gioBatDauTime);
            pstm.setTime(4, gioKetThucTime);
            pstm.setTimestamp(5, tongGioTangCaTimestamp);

            int rowsInserted = pstm.executeUpdate();
            if (rowsInserted > 0) {
                fillTableTangCa();
                JOptionPane.showMessageDialog(null, "Thêm tăng ca thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Không thể thêm tăng ca!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    } catch (SQLIntegrityConstraintViolationException e) {
        JOptionPane.showMessageDialog(null, "Lỗi ràng buộc dữ liệu! Kiểm tra xem nhân sự có tồn tại không.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Lỗi SQL: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(null, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}


private void suaTangCa() {
    String maNhanSu = txtMaNhanSuTangCa.getText().trim();
    String gioBatDau = txtGioBatDauTangCa.getText().trim();
    String gioKetThuc = txtGioKetThucTangCa.getText().trim();
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    String ngayTangCaMoi = (DateNgayTangCa.getDate() != null) ? sdf.format(DateNgayTangCa.getDate()) : "";

    if (maNhanSu.isEmpty() || ngayTangCaMoi.isEmpty() || gioBatDau.isEmpty() || gioKetThuc.isEmpty()) {
        JOptionPane.showMessageDialog(null, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    if (!gioBatDau.matches("\\d{2}:\\d{2}:\\d{2}") || !gioKetThuc.matches("\\d{2}:\\d{2}:\\d{2}")) {
        JOptionPane.showMessageDialog(null, "Giờ không hợp lệ! Định dạng đúng: HH:mm:ss", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    try (Connection conn = JdbcHelper.getConnection()) {
        String checkNhanSuSQL = "SELECT COUNT(*) FROM nhansu WHERE MaNhanSu = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkNhanSuSQL)) {
            checkStmt.setString(1, maNhanSu);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                JOptionPane.showMessageDialog(null, "Mã nhân sự không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        int selectedRow = tblTangCa.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, "Vui lòng chọn bản ghi cần sửa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String ngayTangCaCu = tblTangCa.getValueAt(selectedRow, 1).toString();

        String checkTangCaSQL = "SELECT COUNT(*) FROM tangca WHERE MaNhanSu = ? AND CAST(NgayTangCa AS DATE) = CAST(? AS DATE)";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkTangCaSQL)) {
            checkStmt.setString(1, maNhanSu);
            checkStmt.setString(2, ngayTangCaCu);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                JOptionPane.showMessageDialog(null, "Không có bản ghi tăng ca để sửa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc chắn muốn sửa thông tin tăng ca?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "UPDATE tangca SET NgayTangCa = ?, GioBatDau = ?, GioKetThuc = ?, TongGioTangCa = ? WHERE MaNhanSu = ? AND CAST(NgayTangCa AS DATE) = CAST(? AS DATE)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");
            LocalTime localGioBD = LocalTime.parse(gioBatDau, dtf);
            LocalTime localGioKT = LocalTime.parse(gioKetThuc, dtf);

            Time gioBD = Time.valueOf(localGioBD);
            Time gioKT = Time.valueOf(localGioKT);

            int startMinutes = localGioBD.getHour() * 60 + localGioBD.getMinute();
            int endMinutes = localGioKT.getHour() * 60 + localGioKT.getMinute();

            if (endMinutes <= startMinutes) {
                JOptionPane.showMessageDialog(null, "Giờ kết thúc phải lớn hơn giờ bắt đầu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int totalMinutes = endMinutes - startMinutes;
            int totalHours = totalMinutes / 60;
            int remainingMinutes = totalMinutes % 60;

            // Tạo Timestamp từ tổng giờ và phút
            LocalDate ngayTangCaDate = LocalDate.parse(ngayTangCaMoi);
            LocalDateTime tongGioTangCaLDT = ngayTangCaDate.atTime(totalHours, remainingMinutes);
            Timestamp tongGioTangCaTimestamp = Timestamp.valueOf(tongGioTangCaLDT);

            pstmt.setDate(1, java.sql.Date.valueOf(ngayTangCaDate));
            pstmt.setTime(2, gioBD);
            pstmt.setTime(3, gioKT);
            pstmt.setTimestamp(4, tongGioTangCaTimestamp);
            pstmt.setString(5, maNhanSu);
            pstmt.setString(6, ngayTangCaCu);

            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                fillTableTangCa();
                JOptionPane.showMessageDialog(null, "Sửa thông tin tăng ca thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Không thể sửa tăng ca!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Lỗi SQL: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(null, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}





   
private void xoaNgayTangCa() {
    try {
        int confirm = JOptionPane.showConfirmDialog(
            null, 
            "Bạn có chắc chắn muốn xóa ngày tăng ca này không?", 
            "Xác nhận xóa", 
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (DateNgayTangCa.getDate() == null || txtMaNhanSuTangCa.getText().isEmpty() 
                || txtGioBatDauTangCa.getText().isEmpty() || txtGioKetThucTangCa.getText().isEmpty()) {
                
                JOptionPane.showMessageDialog(null, "Vui lòng chọn ngày tăng ca và nhập mã nhân sự để xóa!");
                return;
            }

            // Chuyển đổi ngày tăng ca và lấy mã nhân sự
            java.sql.Date sqlDate = new java.sql.Date(DateNgayTangCa.getDate().getTime());
            String maNhanSu = txtMaNhanSuTangCa.getText().trim();

            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/quanlynhansu", "root", "Duycuong@123");
            String sql = "DELETE FROM tangca WHERE NgayTangCa = ? AND MaNhanSu = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setDate(1, sqlDate);
            pstmt.setString(2, maNhanSu);

            System.out.println("Xóa: " + sqlDate + " - " + maNhanSu); // Kiểm tra giá trị truyền vào

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(null, "Xóa thành công!");
                DateNgayTangCa.setDate(null);
                txtMaNhanSuTangCa.setText(""); // Reset mã nhân sự
                txtGioBatDauTangCa.setText("");
                txtGioKetThucTangCa.setText("");


            } else {
                JOptionPane.showMessageDialog(null, "Không tìm thấy dữ liệu để xóa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
            fillTableTangCa(); // Cập nhật lại bảng
            pstmt.close();
            conn.close();
        } else {
            JOptionPane.showMessageDialog(null, "Hủy thao tác xóa!");
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Lỗi khi xóa dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}


    private void searchNgayTangCa() {
    try {
        // Lấy kết nối CSDL
        Connection conn = JdbcHelper.getConnection();
        
        // Lấy dữ liệu nhập từ giao diện
        String maNhanSu = txtMaNhanSuTangCa.getText().trim();
        if (maNhanSu.isEmpty() || DateNgayTangCa.getDate() == null) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập Mã Nhân Sự và chọn Ngày Tăng Ca để tìm kiếm!");
            return;
        }

        // Chuyển đổi Ngày Tăng Ca sang dạng java.sql.Date
        java.sql.Date ngayTangCa = new java.sql.Date(DateNgayTangCa.getDate().getTime());

        // Chuẩn bị câu lệnh SQL
        String sql = "SELECT * FROM tangca WHERE MaNhanSu = ? AND NgayTangCa = ?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, maNhanSu);
        pstm.setDate(2, ngayTangCa);

        // Thực thi truy vấn
        ResultSet rs = pstm.executeQuery();
        DefaultTableModel model = (DefaultTableModel) tblTangCa.getModel();
        model.setRowCount(0);
        boolean hasData = false;

        // Duyệt kết quả và thêm vào bảng
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("MaNhanSu"),
                rs.getDate("NgayTangCa"),
                rs.getTime("GioBatDau"),
                rs.getTime("GioKetThuc"),
                rs.getString("TongGioTangCa")
            });
            hasData = true;
        }

        // Kiểm tra xem có dữ liệu hay không
        if (!hasData) {
            JOptionPane.showMessageDialog(null, "Không tìm thấy dữ liệu! Hiển thị lại toàn bộ danh sách.");
            fillTableTangCa();
        } else {
            JOptionPane.showMessageDialog(null, "Đã tìm thấy dữ liệu tăng ca!");
            if (model.getRowCount() == 1) {
                tblTangCa.setRowSelectionInterval(0, 0);
            }
        }

        // Đóng tài nguyên
        rs.close();
        pstm.close();
        conn.close();
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Lỗi khi tìm kiếm! " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        fillTableTangCa();
    }
}
        private void TailaiNgayTangCa() {
        int confirm = JOptionPane.showConfirmDialog(null, "Bạn có muốn làm mới lại dữ liệu không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = JdbcHelper.getConnection();
                String sql = "SELECT * FROM tangca";
                PreparedStatement pstm = conn.prepareStatement(sql);
                ResultSet rs = pstm.executeQuery();
                DefaultTableModel model = (DefaultTableModel) tblTangCa.getModel();
                model.setRowCount(0);
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("MaNhanSu"),
                        rs.getDate("NgayTangCa"),
                        rs.getTime("GioBatDau"),
                        rs.getTime("GioKetThuc"),
                        rs.getString("TongGioTangCa")
                    });
                }
                // Xóa trắng các ô nhập liệu
                txtMaNhanSuTangCa.setText("");
                DateNgayTangCa.setDate(null);
                txtGioBatDauTangCa.setText("");
                txtGioKetThucTangCa.setText("");

                
                rs.close();
                pstm.close();
                conn.close();
                
                JOptionPane.showMessageDialog(null, "Bạn đã làm mới dữ liệu thành công!");
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Lỗi khi tải lại dữ liệu!");
            }
        }
    }



    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jlbLichTrinhTangCa = new javax.swing.JLabel();
        jlbMaNhanSu = new javax.swing.JLabel();
        txtMaNhanSuTangCa = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtGioBatDauTangCa = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        DateNgayTangCa = new com.toedter.calendar.JDateChooser();
        jLabel5 = new javax.swing.JLabel();
        txtGioKetThucTangCa = new javax.swing.JTextField();
        btnThemTangCa = new javax.swing.JButton();
        btnSuaTangCa = new javax.swing.JButton();
        btnXoaTangCa = new javax.swing.JButton();
        btnTaiLaiTangCa = new javax.swing.JButton();
        btnTimKiemTangCa = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTangCa = new javax.swing.JTable();

        setPreferredSize(new java.awt.Dimension(1978, 870));

        jlbLichTrinhTangCa.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        jlbLichTrinhTangCa.setText("Lịch Trình Tăng Ca");

        jlbMaNhanSu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jlbMaNhanSu.setText("Mã nhân sự");

        txtMaNhanSuTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaNhanSuTangCaActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Giờ bắt đầu");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Ngày tăng ca");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Giờ kết thúc");

        btnThemTangCa.setText("Thêm");
        btnThemTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemTangCaActionPerformed(evt);
            }
        });

        btnSuaTangCa.setText("Sửa");
        btnSuaTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaTangCaActionPerformed(evt);
            }
        });

        btnXoaTangCa.setText("Xóa");
        btnXoaTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaTangCaActionPerformed(evt);
            }
        });

        btnTaiLaiTangCa.setText("Tải Lại");
        btnTaiLaiTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiTangCaActionPerformed(evt);
            }
        });

        btnTimKiemTangCa.setText("Tìm kiếm");
        btnTimKiemTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemTangCaActionPerformed(evt);
            }
        });

        tblTangCa.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        tblTangCa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mã Nhân Sự", "Ngày Tăng Ca", "Giờ Bắt Đầu", "Giờ Kết Thúc", "Tổng giờ tăng ca"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblTangCa.setPreferredSize(new java.awt.Dimension(900, 64));
        tblTangCa.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tblTangCaAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        tblTangCa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblTangCaMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblTangCa);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jlbMaNhanSu)
                    .addComponent(btnThemTangCa))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSuaTangCa)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnXoaTangCa))
                    .addComponent(txtMaNhanSuTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnTaiLaiTangCa)
                    .addComponent(DateNgayTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTimKiemTangCa)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(18, 18, 18)
                        .addComponent(txtGioBatDauTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtGioKetThucTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(870, 870, 870))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(541, 541, 541)
                        .addComponent(jlbLichTrinhTangCa))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1177, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jlbLichTrinhTangCa)
                .addGap(43, 43, 43)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtMaNhanSuTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jlbMaNhanSu)
                        .addComponent(txtGioBatDauTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel4)
                        .addComponent(jLabel5)
                        .addComponent(txtGioKetThucTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(DateNgayTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnTaiLaiTangCa)
                        .addComponent(btnTimKiemTangCa))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnThemTangCa)
                        .addComponent(btnSuaTangCa)
                        .addComponent(btnXoaTangCa)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 38, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 604, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtMaNhanSuTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaNhanSuTangCaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaNhanSuTangCaActionPerformed

    private void btnThemTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemTangCaActionPerformed
        themTangCa();
    }//GEN-LAST:event_btnThemTangCaActionPerformed

    private void btnSuaTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaTangCaActionPerformed
        suaTangCa();
    }//GEN-LAST:event_btnSuaTangCaActionPerformed

    private void btnXoaTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaTangCaActionPerformed
        xoaNgayTangCa();
    }//GEN-LAST:event_btnXoaTangCaActionPerformed

    private void btnTaiLaiTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiTangCaActionPerformed
        TailaiNgayTangCa();
    }//GEN-LAST:event_btnTaiLaiTangCaActionPerformed

    private void btnTimKiemTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemTangCaActionPerformed
        searchNgayTangCa();
    }//GEN-LAST:event_btnTimKiemTangCaActionPerformed

    private void tblTangCaAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblTangCaAncestorAdded
        fillTableTangCa();
    }//GEN-LAST:event_tblTangCaAncestorAdded

    private void tblTangCaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblTangCaMouseClicked
        int index = tblTangCa.getSelectedRow();
        FillToTableTangCa(index);
    }//GEN-LAST:event_tblTangCaMouseClicked
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Quanlynhansu_form.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Quanlynhansu_form.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Quanlynhansu_form.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Quanlynhansu_form.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Tangca_Form().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser DateNgayTangCa;
    private javax.swing.JButton btnSuaTangCa;
    private javax.swing.JButton btnTaiLaiTangCa;
    private javax.swing.JButton btnThemTangCa;
    private javax.swing.JButton btnTimKiemTangCa;
    private javax.swing.JButton btnXoaTangCa;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel jlbLichTrinhTangCa;
    private javax.swing.JLabel jlbMaNhanSu;
    private javax.swing.JTable tblTangCa;
    private javax.swing.JTextField txtGioBatDauTangCa;
    private javax.swing.JTextField txtGioKetThucTangCa;
    private javax.swing.JTextField txtMaNhanSuTangCa;
    // End of variables declaration//GEN-END:variables
}
