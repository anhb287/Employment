package View;

import DAO.ChamCongDAO;
import JdbcHelper.JdbcHelper;
import Model.QuanLyNhanSu;
import com.formdev.flatlaf.json.ParseException;
// AWT
import java.awt.event.ItemEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
// Sql
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
// Utill
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.TableModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.text.SimpleDateFormat;
import java.io.FileOutputStream;
// xuat file PDF
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.layout.borders.SolidBorder;
import java.awt.HeadlessException;
import java.io.IOException;
import java.util.Calendar;
import java.util.Locale;

public class QuanLyChamCong extends javax.swing.JFrame {

    public QuanLyChamCong() {
        initComponents();
        setLocationRelativeTo(null);
        loadNhanVienToComboBox();
        loadStatusToComboBox();// Load danh sách nhân viên vào ComboBox

        // Thêm sự kiện cho ComboBox để tải dữ liệu khi chọn nhân viên
        cbxManhanvien.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedItem = (String) cbxManhanvien.getSelectedItem();
                if (selectedItem != null && selectedItem.contains(" - ")) {
                    String maNhanSu = selectedItem.split(" - ")[0]; // Lấy mã nhân sự
                    loadDataToTable(maNhanSu); // Chỉ tải dữ liệu của nhân viên được chọn
                }
            }
        });
    }

    // Trạng thái
    private void loadStatusToComboBox() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Đi làm");
        model.addElement("Nghỉ");
        cbxTrangthai.setModel(model);
    }

    private void loadNhanVienToComboBox() {
        List<String> nhanSuList = new ArrayList<>();
        try {
            // Kết nối với cơ sở dữ liệu
            Connection conn = JdbcHelper.getConnection();

            // Sử dụng câu lệnh SQL có sắp xếp
            String sql = "SELECT MaNhanSu, TenNhanSu FROM NhanSu ORDER BY MaNhanSu";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            // Thêm dữ liệu vào danh sách
            while (rs.next()) {
                String maNhanSu = rs.getString("MaNhanSu");
                String tenNhanSu = rs.getString("TenNhanSu");
                nhanSuList.add(maNhanSu + " - " + tenNhanSu);
            }

            // Đóng kết nối
            rs.close();
            ps.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }

        // Cập nhật vào ComboBox
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (String item : nhanSuList) {
            model.addElement(item);
        }
        cbxManhanvien.setModel(model);
    }

    // Load lại dữ liệu khi làm mới
    private void loadChamCongData() {
        DefaultTableModel model = (DefaultTableModel) tblChamCong.getModel();
        model.setRowCount(0); // Xóa hết dữ liệu cũ trong bảng

        try {
            Connection conn = JdbcHelper.getConnection();
            String sql = "SELECT * FROM ChamCong";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString("MaNhanSu"), // Lấy mã nhân sự
                    rs.getString("TenNhanSu"), // Lấy tên nhân sự từ bảng NhanSu
                    rs.getDate("Ngay"),
                    rs.getString("GioVao"),
                    rs.getString("GioRa"),
                    rs.getDouble("SoGioLam"),
                    rs.getString("TangCa"),
                    rs.getString("CongViec"),
                    rs.getDouble("HeSoLuong")
                };
                model.addRow(row);
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataToTable(String maNhanSu) {
        DefaultTableModel model = (DefaultTableModel) tblChamCong.getModel();
        model.setRowCount(0); // Xóa dữ liệu cũ

        if (maNhanSu == null || maNhanSu.isEmpty()) {
            return; // Nếu chưa chọn nhân viên, không load dữ liệu
        }

        try {
            Connection conn = JdbcHelper.getConnection();
            String sql = "SELECT c.MaNhanSu, n.TenNhanSu, c.Ngay, c.GioVao, c.GioRa, c.SoGioLam, c.TangCa, c.CongViec, c.HeSoLuong "
                    + "FROM ChamCong c JOIN NhanSu n ON c.MaNhanSu = n.MaNhanSu WHERE c.MaNhanSu = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, maNhanSu);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String trangThai = "Đi làm"; // Mặc định là "Đi làm"
                String gioVao = rs.getString("GioVao");
                String gioRa = rs.getString("GioRa");

                // Kiểm tra giờ vào và giờ ra
                if (gioVao == null || gioRa == null) {
                    trangThai = "Nghỉ"; // Nếu không có giờ vào/ra thì trạng thái là "Nghỉ"
                }

                Object[] row = {
                    rs.getString("MaNhanSu"), // Mã nhân sự
                    rs.getString("TenNhanSu"), // Tên nhân sự
                    rs.getDate("Ngay"),
                    rs.getString("GioVao"),
                    rs.getString("GioRa"),
                    rs.getDouble("SoGioLam"),
                    rs.getString("TangCa"),
                    rs.getString("CongViec"),
                    rs.getDouble("HeSoLuong"),
                    trangThai // Thêm trạng thái vào bảng
                };
                model.addRow(row);
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu chấm công!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

// Cham cong nhan vien
    public void chamCong() {
    Connection conn = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    try {
        conn = JdbcHelper.getConnection(); // Kết nối DB

        String selectedItem = (String) cbxManhanvien.getSelectedItem();
        if (selectedItem == null || !selectedItem.contains(" - ")) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Mã nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String maNhanSu = selectedItem.split(" - ")[0].trim();

        // Kiểm tra mã nhân viên có tồn tại không
        String checkSql = "SELECT COUNT(*) FROM nhansu WHERE MaNhanSu = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, maNhanSu);
            ResultSet rsCheck = checkStmt.executeQuery();
            rsCheck.next();
            if (rsCheck.getInt(1) == 0) {
                JOptionPane.showMessageDialog(this, "Lỗi: Mã nhân sự không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        String ngayHienTai = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String gioVaoStr = txtGiovao.getText().trim();
        String gioRaStr = txtGiora.getText().trim();

        if (gioVaoStr.isEmpty()) {
            gioVaoStr = new SimpleDateFormat("HH:mm:ss").format(new Date());
        }

        // Kiểm tra đã chấm công hôm nay chưa
        String sqlCheck = "SELECT MaNhatKy, GioVao, GioRa FROM ChamCong WHERE MaNhanSu = ? AND Ngay = ?";
        ps = conn.prepareStatement(sqlCheck);
        ps.setString(1, maNhanSu);
        ps.setString(2, ngayHienTai);
        rs = ps.executeQuery();

        if (rs.next()) { // Đã có bản ghi hôm nay
            if (rs.getTime("GioRa") == null) {
                gioRaStr = new SimpleDateFormat("HH:mm:ss").format(new Date());
                String sqlUpdate = "UPDATE ChamCong SET GioRa = ?, SoGioLam = TIMESTAMPDIFF(HOUR, GioVao, ?) WHERE MaNhatKy = ?";
                ps = conn.prepareStatement(sqlUpdate);
                ps.setString(1, gioRaStr);
                ps.setString(2, gioRaStr);
                ps.setInt(3, rs.getInt("MaNhatKy"));

                int updated = ps.executeUpdate();
                if (updated > 0) {
                    txtGiora.setText(gioRaStr);
                    JOptionPane.showMessageDialog(this, "Chấm công thành công!\nGiờ ra: " + gioRaStr, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    cbxTrangthai.setSelectedItem("Đã ra ngoài");
                    confirmChuyenTongKetThang(); // Hỏi chuyển form
                }
            } else {
                JOptionPane.showMessageDialog(this, "Nhân viên đã chấm công đủ hôm nay!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                cbxTrangthai.setSelectedItem("Đã chấm công");
                confirmChuyenTongKetThang(); // Hỏi chuyển form
            }
        } else { // Chưa có bản ghi, thêm mới
            String sqlInsert = "INSERT INTO ChamCong (MaNhanSu, Ngay, GioVao) VALUES (?, ?, ?)";
            ps = conn.prepareStatement(sqlInsert);
            ps.setString(1, maNhanSu);
            ps.setString(2, ngayHienTai);
            ps.setString(3, gioVaoStr);

            int inserted = ps.executeUpdate();
            if (inserted > 0) {
                txtGiovao.setText(gioVaoStr);
                JOptionPane.showMessageDialog(this, "Chấm công thành công!\nGiờ vào: " + gioVaoStr, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                cbxTrangthai.setSelectedItem("Đã chấm công");
                confirmChuyenTongKetThang(); // Hỏi chuyển form
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi khi chấm công!\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    } finally {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            // Không cần xử lý
        }
    }
}

// 👉 Hàm hỗ trợ mở form Tổng kết tháng
private void confirmChuyenTongKetThang() {
    int option = JOptionPane.showConfirmDialog(this,
            "Bạn có muốn chuyển sang bảng tổng kết tháng không?",
            "Chuyển sang Tổng kết tháng",
            JOptionPane.YES_NO_OPTION);

    if (option == JOptionPane.YES_OPTION) {
        try {
            QuanLyTongKetThang formTongKetThang = new QuanLyTongKetThang();
            formTongKetThang.setVisible(true);
            this.setVisible(false);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi mở form Tổng kết tháng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}


    // Sửa dữ liệu chấm công
   private void suaChamCong() {
    Connection conn = null;
    PreparedStatement ps = null;

    try {
        conn = JdbcHelper.getConnection(); // Kết nối DB

        // Lấy dữ liệu từ form
        String maNhanSu = cbxManhanvien.getSelectedItem().toString().split(" - ")[0]; // Mã nhân viên
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm:ss");

        String ngay = sdfDate.format(DateNgaychamcong.getDate());
        String gioVao = txtGiovao.getText().trim();
        String gioRa = txtGiora.getText().trim();
        String congViec = txtCongViec.getText();
        String heSoLuong = txtHesoluong.getText();
        String trangThai = cbxTrangthai.getSelectedItem().toString(); // Trạng thái từ ComboBox

        String tangCa = "0"; // Mặc định 0 giờ tăng ca

        // Kiểm tra định dạng giờ vào/ra
        if (!gioVao.matches("\\d{2}:\\d{2}:\\d{2}") || (!gioRa.isEmpty() && !gioRa.matches("\\d{2}:\\d{2}:\\d{2}"))) {
            JOptionPane.showMessageDialog(this, "Định dạng giờ không hợp lệ! (Đúng định dạng: HH:mm:ss)", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Kiểm tra giờ ra không được nhỏ hơn giờ vào
        if (!gioRa.isEmpty() && sdfTime.parse(gioRa).before(sdfTime.parse(gioVao))) {
            JOptionPane.showMessageDialog(this, "Giờ ra không thể nhỏ hơn giờ vào!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Tính giờ tăng ca nếu có
        if (!gioRa.isEmpty()) {
            Date gioRaDate = sdfTime.parse(gioRa);
            Date gioChuanKT = sdfTime.parse("17:00:00");

            if (gioRaDate.after(gioChuanKT)) {
                long millis = gioRaDate.getTime() - gioChuanKT.getTime();
                double gioTangCa = millis / (1000.0 * 60 * 60); // Chuyển millis thành giờ
                tangCa = String.format(Locale.US, "%.2f", gioTangCa); // Đảm bảo dùng dấu chấm
            }
        }

        // Kiểm tra trạng thái hợp lệ (Đi làm hoặc Nghỉ)
        if (!trangThai.equals("Đi làm") && !trangThai.equals("Nghỉ")) {
            JOptionPane.showMessageDialog(this, "Trạng thái không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Câu lệnh UPDATE với trạng thái
        String sql = "UPDATE ChamCong SET Ngay = ?, GioVao = ?, GioRa = ?, TangCa = ?, CongViec = ?, HeSoLuong = ?, TrangThai = ? WHERE MaNhanSu = ? AND Ngay = ?";
        ps = conn.prepareStatement(sql);

        // Gán tham số cho câu lệnh SQL
        ps.setString(1, ngay);
        ps.setString(2, gioVao);
        ps.setString(3, gioRa.isEmpty() ? null : gioRa);  // Nếu không có giờ ra thì là null
        ps.setDouble(4, Double.parseDouble(tangCa));      // Dùng setDouble thay vì setString
        ps.setString(5, congViec);
        ps.setString(6, heSoLuong);
        ps.setString(7, trangThai);
        ps.setString(8, maNhanSu);
        ps.setString(9, ngay);

        int updated = ps.executeUpdate();
        if (updated > 0) {
            JOptionPane.showMessageDialog(this, "Cập nhật trạng thái thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            loadChamCongData();
        } else {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu nào được cập nhật!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi SQL: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    } catch (java.text.ParseException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi khi xử lý thời gian!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    } finally {
        try {
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

    
// Show Data
private void showSelectedChamCongData(int selectedRow) {
    if (selectedRow == -1) {
        return;  // Nếu không có dòng nào được chọn, thoát khỏi phương thức
    }

    if (tblChamCong.getColumnCount() != 10) {
        JOptionPane.showMessageDialog(this, "Bảng chấm công phải có đúng 10 cột! Hãy kiểm tra dữ liệu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;  // Nếu số cột trong bảng không đúng, thông báo lỗi
    }

    try {
        // Lấy dữ liệu từ bảng chấm công
        Object objMaNhanSu = tblChamCong.getValueAt(selectedRow, 0);  // Mã nhân sự
        Object objTenNhanSu = tblChamCong.getValueAt(selectedRow, 1); // Tên nhân sự
        Object objNgay = tblChamCong.getValueAt(selectedRow, 2);  // Ngày chấm công
        Object objGioVao = tblChamCong.getValueAt(selectedRow, 3);  // Giờ vào
        Object objGioRa = tblChamCong.getValueAt(selectedRow, 4);   // Giờ ra
        Object objSoGioLam = tblChamCong.getValueAt(selectedRow, 5); // Số giờ làm
        Object objTangCa = tblChamCong.getValueAt(selectedRow, 6);   // Tăng ca
        Object objCongViec = tblChamCong.getValueAt(selectedRow, 7); // Công việc
        Object objHeSoLuong = tblChamCong.getValueAt(selectedRow, 8); // Hệ số lương
        Object objTrangThai = tblChamCong.getValueAt(selectedRow, 9); // Trạng thái

        // Kiểm tra null và gán giá trị vào các biến
        String maNhanSu = (objMaNhanSu != null) ? objMaNhanSu.toString() : "";
        String tenNhanSu = (objTenNhanSu != null) ? objTenNhanSu.toString() : "";
        String ngayStr = (objNgay != null) ? objNgay.toString() : "";
        String gioVao = (objGioVao != null) ? objGioVao.toString() : "";
        String gioRa = (objGioRa != null) ? objGioRa.toString() : "";
        String soGioLam = (objSoGioLam != null) ? objSoGioLam.toString() : "";
        String tangCa = (objTangCa != null) ? objTangCa.toString() : "";
        String congViec = (objCongViec != null) ? objCongViec.toString() : "";
        String heSoLuong = (objHeSoLuong != null) ? objHeSoLuong.toString() : "";
        String trangThai = (objTrangThai != null) ? objTrangThai.toString() : "";

        // Hiển thị thông tin lên form (không cần gán lại ComboBox)
        // Gán các giá trị vào các trường nhập liệu
        txtGiovao.setText(gioVao);              // Giờ vào
        txtGiora.setText(gioRa);                // Giờ ra
        txtSogiolam.setText(soGioLam);          // Số giờ làm
        txtSogiotangca.setText(tangCa);         // Tăng ca
        txtCongViec.setText(congViec);          // Công việc
        txtHesoluong.setText(heSoLuong);        // Hệ số lương

        // Gán trạng thái vào combobox nếu có
        if (!trangThai.isEmpty()) {
            cbxTrangthai.setSelectedItem(trangThai); // Trạng thái
        }

        // Chuyển đổi ngày và hiển thị trên DatePicker nếu ngày hợp lệ
        if (!ngayStr.isEmpty() && ngayStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date ngay = dateFormat.parse(ngayStr);
            DateNgaychamcong.setDate(ngay); // Hiển thị ngày
        } else {
            DateNgaychamcong.setDate(null); // Nếu không hợp lệ, đặt lại giá trị mặc định
        }

    } catch (ParseException e) {
        JOptionPane.showMessageDialog(this, "Lỗi chuyển đổi ngày!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi hiển thị dữ liệu", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}







    public void exportPDF() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn nơi lưu file PDF");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Documents", "pdf"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.endsWith(".pdf")) {
                    filePath += ".pdf";
                }

                // Khởi tạo tài liệu PDF
                PdfWriter writer = new PdfWriter(new FileOutputStream(filePath));
                PdfDocument pdfDoc = new PdfDocument(writer);
                // Load font Unicode (Arial, Tahoma hoặc Times New Roman)
                try (Document document = new Document(pdfDoc)) {
                    // Load font Unicode (Arial, Tahoma hoặc Times New Roman)
                    String fontPath = "C:/Windows/Fonts/arial.ttf"; // Đổi thành đường dẫn đúng
                    PdfFont unicodeFont = PdfFontFactory.createFont(fontPath, PdfEncodings.IDENTITY_H);

                    // Thêm tiêu đề
                    Paragraph title = new Paragraph("BÁO CÁO CHẤM CÔNG")
                            .setFont(unicodeFont)
                            .setBold()
                            .setFontSize(18)
                            .setTextAlignment(TextAlignment.CENTER);
                    document.add(title);
                    document.add(new Paragraph("\n"));

                    // Lấy dữ liệu từ JTable
                    TableModel model = tblChamCong.getModel();
                    Table table = new Table(model.getColumnCount() + 1).useAllAvailableWidth(); // Thêm 1 cột cho trạng thái

                    // Thêm tiêu đề cột vào bảng
                    for (int i = 0; i < model.getColumnCount(); i++) {
                        table.addHeaderCell(new Cell().add(new Paragraph(model.getColumnName(i)).setFont(unicodeFont).setBold()));
                    }
                    table.addHeaderCell(new Cell().add(new Paragraph("Trạng Thái").setFont(unicodeFont).setBold())); // Cột trạng thái

                    // Thêm dữ liệu vào bảng
                    for (int row = 0; row < model.getRowCount(); row++) {
                        for (int col = 0; col < model.getColumnCount(); col++) {
                            Object cellValue = model.getValueAt(row, col);
                            String text = (cellValue == null) ? "" : cellValue.toString(); // Tránh lỗi null
                            table.addCell(new Cell().add(new Paragraph(text).setFont(unicodeFont)));
                        }

                        // Thêm cột trạng thái
                        Object trangThai = model.getValueAt(row, 8); // Giả sử trạng thái nằm ở cột 8 (cột cuối cùng)
                        String trangThaiText = (trangThai == null) ? "" : trangThai.toString();
                        table.addCell(new Cell().add(new Paragraph(trangThaiText).setFont(unicodeFont)));
                    }

                    // Định dạng bảng
                    table.setBorder(new SolidBorder(1));
                    document.add(table);
                } // Đổi thành đường dẫn đúng

                JOptionPane.showMessageDialog(this, "Xuất file PDF thành công!\nLưu tại: " + filePath, "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (HeadlessException | IOException e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xuất PDF!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
private void timKiemChamCongTheoNgay() {
    // Lấy ngày chấm công từ JDateChooser
    Date ngayChamCong = DateNgaychamcong.getDate();

    if (ngayChamCong == null) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn ngày chấm công!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        return;
    }

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    String ngayCC = sdf.format(ngayChamCong);

    String sql = "SELECT c.MaNhanSu, c.Ngay, c.GioVao, c.GioRa, c.SoGioLam, nv.TenNhanSu, c.TangCa, c.CongViec, c.HeSoLuong, c.TrangThai "
           + "FROM ChamCong c JOIN NhanSu nv ON c.MaNhanSu = nv.MaNhanSu WHERE c.Ngay = ? "
           + "ORDER BY c.MaNhanSu ASC"; // Sắp xếp theo mã nhân viên tăng dần

    
    try (Connection conn = JdbcHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, ngayCC);
        ResultSet rs = ps.executeQuery();

        // Nếu có dữ liệu, hiển thị vào bảng
        DefaultTableModel model = (DefaultTableModel) tblChamCong.getModel();
        model.setRowCount(0); // Xóa dữ liệu cũ trong bảng

        boolean dataFound = false; // Biến để kiểm tra xem có dữ liệu hay không

        while (rs.next()) {
            // Lấy dữ liệu từ ResultSet
            String maNhanSu = rs.getString("MaNhanSu");
            String tenNhanSu = rs.getString("TenNhanSu"); // Lấy tên nhân viên
            String ngay = rs.getString("Ngay");
            String gioVao = rs.getString("GioVao");
            String gioRa = rs.getString("GioRa");
            String soGioLam = rs.getString("SoGioLam");
            String soGioTangCa = rs.getString("TangCa");
            String congViec = rs.getString("CongViec");
            double heSoLuong = rs.getDouble("HeSoLuong");
 String trangThai = rs.getString("TrangThai");
            // Thêm dữ liệu vào bảng
            model.addRow(new Object[]{
                maNhanSu, tenNhanSu, ngay, gioVao, gioRa,
                soGioLam, soGioTangCa, congViec, heSoLuong, trangThai
            });

            dataFound = true; // Đã có dữ liệu
        }

        // Kiểm tra kết quả
        if (dataFound) {
            JOptionPane.showMessageDialog(this, "Dữ liệu chấm công tìm thấy cho ngày: " + ngayCC, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Không tìm thấy dữ liệu chấm công cho ngày: " + ngayCC, "Thông báo", JOptionPane.WARNING_MESSAGE);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm chấm công!\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}


    private void layDanhSachChamCong(String ngayCC) {
        DefaultTableModel model = (DefaultTableModel) tblChamCong.getModel();
        model.setRowCount(0); // Xóa dữ liệu cũ trên bảng

        // Cập nhật câu lệnh SQL để lấy dữ liệu của MaNhanSu, TenNhanSu và TrangThai
        String sql = "SELECT MaNhanSu, TenNhanSu, Ngay, GioVao, GioRa, SoGioLam, TangCa, CongViec, HeSoLuong, TrangThai "
                + "FROM ChamCong cc "
                + "JOIN NhanSu ns ON cc.MaNhanSu = ns.MaNhanSu "
                + "WHERE Ngay = ?";

        try (Connection conn = JdbcHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ngayCC);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String maNV = rs.getString("MaNhanSu");
                String tenNV = rs.getString("TenNhanSu");  // Lấy tên nhân sự từ bảng NhanSu
                Date ngayChamCong = rs.getDate("Ngay");
                String gioVao = rs.getString("GioVao");
                String gioRa = rs.getString("GioRa");
                float soGioLam = rs.getFloat("SoGioLam");
                float soGioTangCa = rs.getFloat("TangCa");
                String congViec = rs.getString("CongViec");
                float heSoLuong = rs.getFloat("HeSoLuong");
                String trangThai = rs.getString("TrangThai"); // Lấy trạng thái từ bảng ChamCong

                // Thêm dữ liệu vào bảng, bây giờ có thêm tên nhân sự và trạng thái
                model.addRow(new Object[]{maNV, tenNV, ngayChamCong, gioVao, gioRa, soGioLam, soGioTangCa, congViec, heSoLuong, trangThai});
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi truy vấn dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Lam moi form cham cong
    private void lamMoiForm() {
        // Xóa toàn bộ dữ liệu trên bảng
        DefaultTableModel model = (DefaultTableModel) tblChamCong.getModel();
        model.setRowCount(0); // Xóa tất cả dòng trong bảng

        // Reset các ô nhập liệu
        cbxManhanvien.setSelectedIndex(-1); // Không chọn nhân viên nào
        DateNgaychamcong.setDate(null); // Xóa ngày chấm công
        txtGiovao.setText(""); // Giờ vào
        txtGiora.setText(""); // Giờ ra
        txtCongViec.setText(""); // Công việc
        txtSogiolam.setText(""); // Số giờ làm
        txtSogiotangca.setText(""); // Số giờ tăng ca
        txtHesoluong.setText(""); // Hệ số lương
        // Reset trạng thái nếu cần (nếu có trường trạng thái cho nhân viên)
    }

// Tinh gio lam cho nhan vien cu the
    public float tinhTongGioLamNhanVien(String ngayCC, String maNV) {
        String sql = "SELECT SUM(SoGioLam) AS TongGioLam FROM ChamCong WHERE Ngay = ? AND MaNhanSu = ?";

        try (Connection conn = JdbcHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ngayCC);
            ps.setString(2, maNV);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getFloat("TongGioLam"); // Lấy tổng giờ làm
            }
        } catch (SQLException e) {
            // Log lỗi nếu cần
        }
        return 0; // Nếu có lỗi hoặc không có dữ liệu, trả về 0
    }

// Load du lieu len table sau khi xoa du lieu cham cong
    private void loadDataToTable() {
        try {
            ChamCongDAO dao = new ChamCongDAO(JdbcHelper.getConnection());
            List<Model.QuanLyChamCong> list = dao.getAllChamCong();
            DefaultTableModel model = (DefaultTableModel) tblChamCong.getModel();
            model.setRowCount(0); // Xóa dữ liệu cũ

            for (Model.QuanLyChamCong cc : list) {
                // Cập nhật để lấy mã nhân sự và tên nhân sự từ đối tượng QuanLyChamCong
                String maNV = cc.getMaNhanSu();
                String tenNV = cc.getTenNhanSu(); // Lấy tên nhân sự từ đối tượng
                String trangThai = cc.getTrangThai(); // Lấy trạng thái từ đối tượng QuanLyChamCong

                // Thêm dòng vào bảng với mã nhân sự, tên nhân sự và các thông tin khác
                model.addRow(new Object[]{
                    maNV,
                    tenNV, // Thêm tên nhân sự vào bảng
                    cc.getNgay(),
                    cc.getGioVao(),
                    cc.getGioRa(),
                    cc.getSoGioLam(),
                    cc.getTangCa(),
                    cc.getCongViec(),
                    cc.getHeSoLuong(),
                    trangThai // Thêm trạng thái vào bảng
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jSpinner1 = new javax.swing.JSpinner();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblChamCong = new javax.swing.JTable();
        btnChamcong = new javax.swing.JButton();
        btnXuachamcong = new javax.swing.JButton();
        cbxManhanvien = new javax.swing.JComboBox<>();
        DateNgaychamcong = new com.toedter.calendar.JDateChooser();
        btnXoachamcong = new javax.swing.JButton();
        btnTailaichamcong = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        txtCongViec = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtSogiolam = new javax.swing.JTextField();
        txtSogiotangca = new javax.swing.JTextField();
        txtHesoluong = new javax.swing.JTextField();
        btnTinhgiolam = new javax.swing.JButton();
        btnXuatPDF = new javax.swing.JButton();
        btnTimKiem = new javax.swing.JButton();
        txtGiovao = new javax.swing.JTextField();
        txtGiora = new javax.swing.JTextField();
        cbxTrangthai = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Quản lý Chấm Công");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Mã Nhân Viên");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Giờ Vào");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Giờ ra");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Ngày chấm công");

        tblChamCong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã nhân viên", "Tên nhân viên", "Ngày chấm công", "Giờ vào", "Giờ ra", "Số giờ làm", "Số giờ tăng ca", "Công việc", "Hệ số lương", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblChamCong.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tblChamCongAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        tblChamCong.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblChamCongMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblChamCong);

        btnChamcong.setText("Chấm Công");
        btnChamcong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChamcongActionPerformed(evt);
            }
        });

        btnXuachamcong.setText("Sửa Dữ Liệu Chấm Công ");
        btnXuachamcong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXuachamcongActionPerformed(evt);
            }
        });

        cbxManhanvien.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "..." }));
        cbxManhanvien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbxManhanvienActionPerformed(evt);
            }
        });

        btnXoachamcong.setText("Xóa Dữ Liệu Chấm Công");
        btnXoachamcong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoachamcongActionPerformed(evt);
            }
        });

        btnTailaichamcong.setText("Làm Mới");
        btnTailaichamcong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTailaichamcongActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Công việc ");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setText("Số giờ tăng ca");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("Hệ số lương");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Số giờ làm ");

        btnTinhgiolam.setText("Tính Tổng Giờ Làm");
        btnTinhgiolam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTinhgiolamActionPerformed(evt);
            }
        });

        btnXuatPDF.setText("Xuất Dữ Liệu");
        btnXuatPDF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXuatPDFActionPerformed(evt);
            }
        });

        btnTimKiem.setText("Tìm Kiếm Chấm Công");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("Trạng thái");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(btnChamcong)
                                .addGap(18, 18, 18)
                                .addComponent(btnXuachamcong)
                                .addGap(18, 18, 18)
                                .addComponent(btnXoachamcong))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(45, 45, 45)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel3)
                                            .addComponent(jLabel8)
                                            .addComponent(jLabel9)
                                            .addComponent(jLabel11))
                                        .addGap(35, 35, 35))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addContainerGap()
                                        .addComponent(jLabel6)
                                        .addGap(18, 18, 18)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cbxManhanvien, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(DateNgaychamcong, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                                    .addComponent(txtSogiotangca)
                                    .addComponent(txtHesoluong)
                                    .addComponent(cbxTrangthai, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(178, 178, 178)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING)
                                                .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(jLabel7))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(txtCongViec, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                                            .addComponent(txtGiovao)
                                            .addComponent(txtGiora)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel10)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtSogiolam, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(62, 62, 62))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(btnTailaichamcong)
                                .addGap(18, 18, 18)
                                .addComponent(btnTinhgiolam)
                                .addGap(18, 18, 18)
                                .addComponent(btnXuatPDF)
                                .addGap(18, 18, 18)
                                .addComponent(btnTimKiem)
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGap(373, 373, 373)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtGiovao, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbxManhanvien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel5)
                                    .addComponent(txtGiora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(27, 27, 27)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel7)
                                    .addComponent(txtCongViec, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtSogiotangca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel8)))
                            .addComponent(jLabel6))
                        .addGap(25, 25, 25)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(txtSogiolam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel9)
                            .addComponent(txtHesoluong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(DateNgaychamcong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbxTrangthai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnXuachamcong)
                    .addComponent(btnChamcong)
                    .addComponent(btnXoachamcong)
                    .addComponent(btnTailaichamcong)
                    .addComponent(btnTinhgiolam)
                    .addComponent(btnXuatPDF)
                    .addComponent(btnTimKiem))
                .addGap(10, 10, 10)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cbxManhanvienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxManhanvienActionPerformed

    }//GEN-LAST:event_cbxManhanvienActionPerformed

    private void tblChamCongAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblChamCongAncestorAdded
        //fillTableChamCong();
    }//GEN-LAST:event_tblChamCongAncestorAdded

    private void tblChamCongMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblChamCongMouseClicked
        int index = tblChamCong.getSelectedRow(); // Lấy chỉ số dòng được chọn
        if (index >= 0) {
            showSelectedChamCongData(index); // Hiển thị dữ liệu lên các ô nhập liệu
        }
    }//GEN-LAST:event_tblChamCongMouseClicked

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        loadNhanVienToComboBox();
        cbxManhanvien.setSelectedIndex(-1); // Không chọn ai khi mở form
    }//GEN-LAST:event_formWindowOpened

    private void btnXuatPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatPDFActionPerformed
        exportPDF();
    }//GEN-LAST:event_btnXuatPDFActionPerformed

    private void btnChamcongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChamcongActionPerformed
        chamCong();
    }//GEN-LAST:event_btnChamcongActionPerformed

    private void btnXuachamcongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuachamcongActionPerformed
        suaChamCong();
    }//GEN-LAST:event_btnXuachamcongActionPerformed

    private void btnTailaichamcongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTailaichamcongActionPerformed
        lamMoiForm();
    }//GEN-LAST:event_btnTailaichamcongActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        btnTimKiem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timKiemChamCongTheoNgay();
            }
        });
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void btnTinhgiolamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTinhgiolamActionPerformed
        try {
            // ✅ Kiểm tra ngày chấm công có được chọn không
            if (DateNgaychamcong.getDate() == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn ngày chấm công!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ✅ Lấy ngày chấm công từ JDateChooser
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String ngayCC = sdf.format(DateNgaychamcong.getDate());

            // ✅ Lấy tháng và năm từ ngày chấm công
            Calendar cal = Calendar.getInstance();
            cal.setTime(sdf.parse(ngayCC));
            int thang = cal.get(Calendar.MONTH) + 1; // Tháng (1 - 12)
            int nam = cal.get(Calendar.YEAR); // Năm

            // ✅ Kiểm tra mã nhân viên trong ComboBox
            Object selectedNV = cbxManhanvien.getSelectedItem();
            if (selectedNV == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn mã nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String maNVStr = selectedNV.toString().trim(); // Lấy chuỗi "NV001-Nguyễn Văn An"

            // ✅ Tách lấy mã nhân viên (NV001)
            String[] parts = maNVStr.split("-");
            if (parts.length == 0) {
                JOptionPane.showMessageDialog(this, "Mã nhân viên không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String maNV = parts[0].trim(); // Lấy "NV001"

            // ✅ Gọi phương thức tính tổng giờ làm
            ChamCongDAO dao = new ChamCongDAO(JdbcHelper.getConnection());
            float tongGioLam = dao.tinhTongGioLamThang(maNV, thang, nam); // Sử dụng tháng và năm đã lấy được

            // ✅ Hiển thị kết quả
            JOptionPane.showMessageDialog(this, "Tổng số giờ làm của nhân viên " + maNV + " vào ngày " + ngayCC + " là: " + tongGioLam + " giờ");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tính tổng giờ làm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTinhgiolamActionPerformed

    private void btnXoachamcongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoachamcongActionPerformed
     try {
            // ✅ Kiểm tra xem có chọn dòng nào chưa
            int selectedRow = tblChamCong.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng để xóa!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ✅ Lấy mã nhân sự từ bảng (Giả sử maNhanSu ở cột 0)
            String maNhanSu = (String) tblChamCong.getValueAt(selectedRow, 0); // Lấy giá trị của cột 0 là mã nhân sự

            // ✅ Hỏi xác nhận trước khi xóa
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa bản ghi này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            // ✅ Gọi phương thức xóa trong DAO
            ChamCongDAO dao = new ChamCongDAO(JdbcHelper.getConnection());
            boolean deleted = dao.xoaChamCong(maNhanSu); // Truyền đúng mã nhân sự

            if (deleted) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                // loadDataToTable(); // Gọi lại phương thức để cập nhật bảng
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

        } catch (HeadlessException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi xóa dữ liệu!" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnXoachamcongActionPerformed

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
            java.util.logging.Logger.getLogger(QuanLyChamCong.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(QuanLyChamCong.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(QuanLyChamCong.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(QuanLyChamCong.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            new QuanLyChamCong().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser DateNgaychamcong;
    private javax.swing.JButton btnChamcong;
    private javax.swing.JButton btnTailaichamcong;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnTinhgiolam;
    private javax.swing.JButton btnXoachamcong;
    private javax.swing.JButton btnXuachamcong;
    private javax.swing.JButton btnXuatPDF;
    private javax.swing.JComboBox<String> cbxManhanvien;
    private javax.swing.JComboBox<String> cbxTrangthai;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTable tblChamCong;
    private javax.swing.JTextField txtCongViec;
    private javax.swing.JTextField txtGiora;
    private javax.swing.JTextField txtGiovao;
    private javax.swing.JTextField txtHesoluong;
    private javax.swing.JTextField txtSogiolam;
    private javax.swing.JTextField txtSogiotangca;
    // End of variables declaration//GEN-END:variables
}
