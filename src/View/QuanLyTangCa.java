/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;
import java.sql.Time;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.sql.*;
import JdbcHelper.JdbcHelper;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.regex.Pattern;
import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.sql.SQLIntegrityConstraintViolationException; // Thêm dòng này
import java.time.LocalDate;
import java.time.LocalDateTime;

public class QuanLyTangCa extends javax.swing.JFrame {


    private DefaultTableModel model;
    private Connection conn;

    public QuanLyTangCa() {
        initComponents();
        setLocationRelativeTo(this);
        model = (DefaultTableModel) tblTangCa.getModel();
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
        JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu tăng ca!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Lỗi chuyển đổi ngày hoặc giờ tăng ca!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}


  private void themTangCa() {
    try {
        Connection conn = JdbcHelper.getConnection();

        // Xác nhận thêm tăng ca
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn thêm ngày tăng ca?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Lấy dữ liệu từ giao diện
        String maNhanSuStr = txtMaNhanSuTangCa.getText().trim();
        Date ngayTangCa = DateNgayTangCa.getDate();
        String gioBatDau = txtGioBatDauTangCa.getText().trim();
        String gioKetThuc = txtGioKetThucTangCa.getText().trim();

        // Kiểm tra dữ liệu đầu vào
        if (maNhanSuStr.isEmpty() || ngayTangCa == null || gioBatDau.isEmpty() || gioKetThuc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // **Chuẩn hóa giờ phút (bỏ giây nếu có)**
        gioBatDau = gioBatDau.split(":").length >= 2 ? gioBatDau.substring(0, 5) : gioBatDau;
        gioKetThuc = gioKetThuc.split(":").length >= 2 ? gioKetThuc.substring(0, 5) : gioKetThuc;

        // Kiểm tra định dạng giờ
        if (!isValidTime(gioBatDau) || !isValidTime(gioKetThuc)) {
            JOptionPane.showMessageDialog(this, "Giờ bắt đầu và kết thúc phải theo định dạng HH:mm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Chuyển đổi dữ liệu để kiểm tra trùng lặp
        java.sql.Date sqlNgayTangCa = new java.sql.Date(ngayTangCa.getTime());

        // **KIỂM TRA XEM NHÂN VIÊN CÓ TỒN TẠI TRONG BẢNG NHÂN SỰ KHÔNG**
        String checkNhanSuSQL = "SELECT COUNT(*) FROM nhansu WHERE MaNhanSu = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkNhanSuSQL)) {
            checkStmt.setString(1, maNhanSuStr);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                JOptionPane.showMessageDialog(this, "Mã nhân sự không tồn tại trong hệ thống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // **KIỂM TRA XEM NHÂN VIÊN ĐÃ CÓ NGÀY TĂNG CA NÀY CHƯA**
        String checkSql = "SELECT COUNT(*) FROM tangca WHERE MaNhanSu = ? AND NgayTangCa = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, maNhanSuStr);
            checkStmt.setDate(2, sqlNgayTangCa);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            if (count > 0) {
                JOptionPane.showMessageDialog(this, "Nhân sự này đã có ngày tăng ca trong dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Chuyển đổi giờ sang phút để tính tổng thời gian tăng ca
        int startMinutes = Integer.parseInt(gioBatDau.split(":")[0]) * 60 + Integer.parseInt(gioBatDau.split(":")[1]);
        int endMinutes = Integer.parseInt(gioKetThuc.split(":")[0]) * 60 + Integer.parseInt(gioKetThuc.split(":")[1]);

        if (endMinutes <= startMinutes) {
            JOptionPane.showMessageDialog(this, "Giờ kết thúc phải lớn hơn giờ bắt đầu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Tính tổng giờ làm thêm theo dạng "X giờ Y phút"
        int totalMinutes = endMinutes - startMinutes;
        int totalHours = totalMinutes / 60;
        int remainingMinutes = totalMinutes % 60;
        String totalTimeFormatted = totalHours + " giờ " + remainingMinutes + " phút";

        // **THÊM DỮ LIỆU VÀO CSDL**
        String sql = "INSERT INTO tangca (MaNhanSu, NgayTangCa, GioBatDau, GioKetThuc, TongGioTangCa) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, maNhanSuStr);
            pstm.setDate(2, sqlNgayTangCa);
            pstm.setString(3, gioBatDau);
            pstm.setString(4, gioKetThuc);
            pstm.setString(5, totalTimeFormatted); // Lưu tổng giờ tăng ca dưới dạng chuỗi

            // Thực thi truy vấn
            int rowsInserted = pstm.executeUpdate();
            if (rowsInserted > 0) {
                fillTableTangCa(); // Cập nhật lại bảng hiển thị
                JOptionPane.showMessageDialog(this, "Thêm tăng ca thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                
            } else {
                JOptionPane.showMessageDialog(this, "Không thể thêm tăng ca!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    } catch (SQLIntegrityConstraintViolationException e) {
        JOptionPane.showMessageDialog(this, "Lỗi ràng buộc dữ liệu! Kiểm tra xem nhân sự có tồn tại không.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Lỗi SQL: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
e.printStackTrace();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Mã nhân sự phải là chữ hoặc số!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
    } catch (NullPointerException ex) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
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
            this, 
            "Bạn có chắc chắn muốn xóa ngày tăng ca này không?", 
            "Xác nhận xóa", 
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (DateNgayTangCa.getDate() == null || txtMaNhanSuTangCa.getText().isEmpty() 
                || txtGioBatDauTangCa.getText().isEmpty() || txtGioKetThucTangCa.getText().isEmpty()) {
                
                JOptionPane.showMessageDialog(this, "Vui lòng chọn ngày tăng ca và nhập mã nhân sự để xóa!");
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
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                DateNgayTangCa.setDate(null);
                txtMaNhanSuTangCa.setText(""); // Reset mã nhân sự
                txtGioBatDauTangCa.setText("");
                txtGioKetThucTangCa.setText("");


            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy dữ liệu để xóa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
            fillTableTangCa(); // Cập nhật lại bảng
            pstmt.close();
            conn.close();
        } else {
            JOptionPane.showMessageDialog(this, "Hủy thao tác xóa!");
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi xóa dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}


private void searchNgayTangCa() {
    try {
        // Lấy kết nối CSDL
        Connection conn = JdbcHelper.getConnection();
        
        // Lấy dữ liệu nhập từ giao diện
        String maNhanSu = txtMaNhanSuTangCa.getText().trim();
        if (maNhanSu.isEmpty() || DateNgayTangCa.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã Nhân Sự và chọn Ngày Tăng Ca để tìm kiếm!");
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
            JOptionPane.showMessageDialog(this, "Không tìm thấy dữ liệu! Hiển thị lại toàn bộ danh sách.");
            fillTableTangCa();
        } else {
            JOptionPane.showMessageDialog(this, "Đã tìm thấy dữ liệu tăng ca!");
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
        JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm! " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        fillTableTangCa();
    }
}
        private void TailaiNgayTangCa() {
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có muốn làm mới lại dữ liệu không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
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
                
                JOptionPane.showMessageDialog(this, "Bạn đã làm mới dữ liệu thành công!");
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi tải lại dữ liệu!");
            }
        }
    }



    


    
    
    
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jlbLichTrinhTangCa = new javax.swing.JLabel();
        DateNgayTangCa = new com.toedter.calendar.JDateChooser();
        jlbMaNhanSu = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnXoaTangCa = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        btnTimKiemTangCa = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTangCa = new javax.swing.JTable();
        btnThemTangCa = new javax.swing.JButton();
        btnSuaTangCa = new javax.swing.JButton();
        btnTaiLaiTangCa = new javax.swing.JButton();
        txtMaNhanSuTangCa = new javax.swing.JTextField();
        txtGioBatDauTangCa = new javax.swing.JTextField();
        txtGioKetThucTangCa = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(0, 204, 204));

        jlbLichTrinhTangCa.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        jlbLichTrinhTangCa.setText("Lịch Trình Tăng Ca");

        jlbMaNhanSu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jlbMaNhanSu.setText("Mã nhân sự");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Giờ bắt đầu");

        btnXoaTangCa.setText("Xóa");
        btnXoaTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaTangCaActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Giờ kết thúc");

        btnTimKiemTangCa.setText("Tìm kiếm");
        btnTimKiemTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemTangCaActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Ngày tăng ca");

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

        btnTaiLaiTangCa.setText("Tải Lại");
        btnTaiLaiTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiTangCaActionPerformed(evt);
            }
        });

        txtMaNhanSuTangCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaNhanSuTangCaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(45, 59, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnThemTangCa)
                                .addGap(76, 76, 76)
                                .addComponent(btnSuaTangCa)
                                .addGap(51, 51, 51)
                                .addComponent(btnXoaTangCa)
                                .addGap(69, 69, 69)
                                .addComponent(btnTaiLaiTangCa)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(jlbMaNhanSu))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(DateNgayTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtMaNhanSuTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING))
                                .addGap(18, 18, 18)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txtGioBatDauTangCa)
                                .addComponent(txtGioKetThucTangCa, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE))
                            .addComponent(btnTimKiemTangCa, javax.swing.GroupLayout.Alignment.TRAILING)))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 696, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(51, 51, 51))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jlbLichTrinhTangCa)
                .addGap(294, 294, 294))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jlbLichTrinhTangCa)
                .addGap(43, 43, 43)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMaNhanSuTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jlbMaNhanSu)
                    .addComponent(txtGioBatDauTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 58, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(DateNgayTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(btnTaiLaiTangCa)
                                .addComponent(btnTimKiemTangCa)
                                .addComponent(btnXoaTangCa))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(btnThemTangCa)
                                .addComponent(btnSuaTangCa))))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel5)
                        .addComponent(txtGioKetThucTangCa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblTangCaAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblTangCaAncestorAdded
fillTableTangCa();
    }//GEN-LAST:event_tblTangCaAncestorAdded

    private void tblTangCaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblTangCaMouseClicked
        int index = tblTangCa.getSelectedRow();
        FillToTableTangCa(index);

    }//GEN-LAST:event_tblTangCaMouseClicked

    private void btnTaiLaiTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiTangCaActionPerformed
    TailaiNgayTangCa();
    }//GEN-LAST:event_btnTaiLaiTangCaActionPerformed

    private void btnThemTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemTangCaActionPerformed
        themTangCa();
    }//GEN-LAST:event_btnThemTangCaActionPerformed

    private void txtMaNhanSuTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaNhanSuTangCaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaNhanSuTangCaActionPerformed

    private void btnSuaTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaTangCaActionPerformed
        suaTangCa();
    }//GEN-LAST:event_btnSuaTangCaActionPerformed

    private void btnXoaTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaTangCaActionPerformed
        xoaNgayTangCa();
    }//GEN-LAST:event_btnXoaTangCaActionPerformed

    private void btnTimKiemTangCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemTangCaActionPerformed
        searchNgayTangCa();
    }//GEN-LAST:event_btnTimKiemTangCaActionPerformed

    /**
     * @param args the command line arguments
     */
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
            java.util.logging.Logger.getLogger(QuanLyTangCa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(QuanLyTangCa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(QuanLyTangCa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(QuanLyTangCa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new QuanLyTangCa().setVisible(true);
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

    private boolean kiemTraMaNhanSu(String maNhanSu) {
        
     return false;
        
    }
}
