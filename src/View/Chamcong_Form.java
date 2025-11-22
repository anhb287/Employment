package View;
//Tính Tổng giờ tăng ca

import java.time.LocalTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

import DAO.ChamCongDAO;
import JdbcHelper.JdbcHelper;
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
import javax.swing.plaf.basic.BasicInternalFrameUI;

public class Chamcong_Form extends javax.swing.JInternalFrame {

    public Chamcong_Form() {
        initComponents();
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        BasicInternalFrameUI ui = (BasicInternalFrameUI) this.getUI();
        ui.setNorthPane(null);
        loadNhanVienToComboBox();  // Load danh sách nhân viên vào ComboBox
        loadChamCongData();
        loadDataToTable();
        loadStatusToComboBox();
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
            JOptionPane.showMessageDialog(null, "Lỗi khi tải dữ liệu nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(null, "Lỗi tải dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(null, "Lỗi khi tải dữ liệu chấm công!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

// Cham cong nhan vien
    public void chamCong() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = JdbcHelper.getConnection(); // Kết nối DB

            // Lấy mã nhân viên từ JComboBox
            String selectedItem = (String) cbxManhanvien.getSelectedItem();
            if (selectedItem == null || !selectedItem.contains(" - ")) {
                JOptionPane.showMessageDialog(null, "Vui lòng chọn Mã nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String maNhanSu = selectedItem.split(" - ")[0].trim(); // Lấy phần mã từ "NV001 - Nguyễn Văn A"

            // Kiểm tra mã nhân viên có tồn tại không
            String checkSql = "SELECT COUNT(*) FROM nhansu WHERE MaNhanSu = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, maNhanSu);
                ResultSet rsCheck = checkStmt.executeQuery();
                rsCheck.next();

                if (rsCheck.getInt(1) == 0) {
                    JOptionPane.showMessageDialog(null, "Lỗi: Mã nhân sự không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    rsCheck.close();
                    checkStmt.close();
                    return;
                }
                rsCheck.close();
            }

            // Lấy ngày hiện tại
            String ngayHienTai = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

            // Lấy giờ vào và giờ ra từ JTextField (mặc định nếu trống)
            String gioVaoStr = txtGiovao.getText().trim();
            String gioRaStr = txtGiora.getText().trim();

            if (gioVaoStr.isEmpty()) {
                gioVaoStr = new SimpleDateFormat("HH:mm:ss").format(new Date()); // Lấy giờ hiện tại
            }

            // Kiểm tra nhân viên đã chấm công chưa
            String sqlCheck = "SELECT MaNhatKy, GioVao, GioRa FROM ChamCong WHERE MaNhanSu = ? AND Ngay = ?";
            ps = conn.prepareStatement(sqlCheck);
            ps.setString(1, maNhanSu);
            ps.setString(2, ngayHienTai);
            rs = ps.executeQuery();

            if (rs.next()) { // Nếu đã có bản ghi chấm công hôm nay
                if (rs.getTime("GioRa") == null) { // Nếu chưa có giờ ra thì cập nhật giờ ra
                    gioRaStr = new SimpleDateFormat("HH:mm:ss").format(new Date()); // Lấy giờ ra hiện tại
                    String sqlUpdate = "UPDATE ChamCong SET GioRa = ?, SoGioLam = TIMESTAMPDIFF(HOUR, GioVao, ?) WHERE MaNhatKy = ?";
                    ps = conn.prepareStatement(sqlUpdate);
                    ps.setString(1, gioRaStr);
                    ps.setString(2, gioRaStr);
                    ps.setInt(3, rs.getInt("MaNhatKy"));

                    int updated = ps.executeUpdate();
                    if (updated > 0) {
                        txtGiora.setText(gioRaStr); // Cập nhật JTextField Giờ ra
                        JOptionPane.showMessageDialog(null, "Chấm công thành công!\nGiờ ra: " + gioRaStr, "Thông báo", JOptionPane.INFORMATION_MESSAGE);

                        // Cập nhật trạng thái trong JComboBox
                        cbxTrangthai.setSelectedItem("Đã ra ngoài"); // Cập nhật trạng thái
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Nhân viên đã chấm công đủ hôm nay!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    cbxTrangthai.setSelectedItem("Đã chấm công"); // Cập nhật trạng thái
                }
            } else { // Nếu chưa có bản ghi chấm công hôm nay, thêm mới
                String sqlInsert = "INSERT INTO ChamCong (MaNhanSu, Ngay, GioVao) VALUES (?, ?, ?)";
                ps = conn.prepareStatement(sqlInsert);
                ps.setString(1, maNhanSu);
                ps.setString(2, ngayHienTai);
                ps.setString(3, gioVaoStr);

                int inserted = ps.executeUpdate();
                if (inserted > 0) {
                    txtGiovao.setText(gioVaoStr); // Cập nhật JTextField Giờ vào
                    JOptionPane.showMessageDialog(null, "Chấm công thành công!\nGiờ vào: " + gioVaoStr, "Thông báo", JOptionPane.INFORMATION_MESSAGE);

                    // Hiển thị thông báo Yes/No để chuyển sang bảng tổng kết tháng
                    int option = JOptionPane.showConfirmDialog(null,
                            "Bạn có muốn chuyển sang bảng tổng kết tháng không?",
                            "Chuyển sang Tổng kết tháng",
                            JOptionPane.YES_NO_OPTION);

                    if (option == JOptionPane.YES_OPTION) {
                        try {
                            // Kiểm tra và mở form Tổng kết tháng
                            QuanLyTongKetThang formTongKetThang = new QuanLyTongKetThang();
                            formTongKetThang.setVisible(true);
                            this.setVisible(false); // Ẩn form hiện tại
                        } catch (SQLException e) {
                            JOptionPane.showMessageDialog(null, "Lỗi khi mở form Tổng kết tháng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        }
                    }

                    // Cập nhật trạng thái trong JComboBox
                    cbxTrangthai.setSelectedItem("Đã chấm công"); // Cập nhật trạng thái
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Lỗi khi chấm công!\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
            }
        }
    }

    //sửa chấm công 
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
                JOptionPane.showMessageDialog(null, "Định dạng giờ không hợp lệ! (Đúng định dạng: HH:mm:ss)", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Kiểm tra giờ ra không được nhỏ hơn giờ vào
            if (!gioRa.isEmpty() && sdfTime.parse(gioRa).before(sdfTime.parse(gioVao))) {
                JOptionPane.showMessageDialog(null, "Giờ ra không thể nhỏ hơn giờ vào!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(null, "Trạng thái không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(null, "Cập nhật trạng thái thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                loadChamCongData();
            } else {
                JOptionPane.showMessageDialog(null, "Không có dữ liệu nào được cập nhật!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Lỗi SQL: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (java.text.ParseException ex) {
            JOptionPane.showMessageDialog(null, "Lỗi khi xử lý thời gian!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void showSelectedChamCongData(int selectedRow) {
        if (selectedRow == -1) {
            return;
        }

        try {
            // Lấy dữ liệu từ bảng, dùng String.valueOf để tránh lỗi kiểu dữ liệu
            String maNhanSu = String.valueOf(tblChamCong.getValueAt(selectedRow, 0));

            Object objNgay = tblChamCong.getValueAt(selectedRow, 2); // Ngày chấm công ở cột 2 trong ảnh
            String ngayStr = "";
            if (objNgay instanceof java.sql.Date) {
                ngayStr = objNgay.toString(); // yyyy-MM-dd
            } else {
                ngayStr = String.valueOf(objNgay);
            }

            String gioVao = String.valueOf(tblChamCong.getValueAt(selectedRow, 3));
            String gioRa = String.valueOf(tblChamCong.getValueAt(selectedRow, 4));
            String soGioLam = String.valueOf(tblChamCong.getValueAt(selectedRow, 5));
            String tangCa = String.valueOf(tblChamCong.getValueAt(selectedRow, 6));
            String congViec = String.valueOf(tblChamCong.getValueAt(selectedRow, 7));
            String heSoLuong = String.valueOf(tblChamCong.getValueAt(selectedRow, 8));
            String trangThai = String.valueOf(tblChamCong.getValueAt(selectedRow, 9));

            // Gán vào giao diện
            cbxManhanvien.setSelectedItem(maNhanSu);
            txtGiovao.setText(gioVao);
            txtGiora.setText(gioRa);
            txtSogiolam.setText(soGioLam);
            txtSogiotangca.setText(tangCa);
            txtCongViec.setText(congViec);
            txtHesoluong.setText(heSoLuong);
            cbxTrangthai.setSelectedItem(trangThai);

            // Chuyển đổi ngày
            if (!ngayStr.isEmpty() && ngayStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date ngay = dateFormat.parse(ngayStr);
                DateNgaychamcong.setDate(ngay);
            } else {
                DateNgaychamcong.setDate(null);
            }

        } catch (ParseException e) {
            JOptionPane.showMessageDialog(null, "Lỗi chuyển đổi ngày!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            Logger.getLogger(QuanLyChamCong.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void exportPDF() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn nơi lưu file PDF");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Documents", "pdf"));

        int userSelection = fileChooser.showSaveDialog(null);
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

                JOptionPane.showMessageDialog(null, "Xuất file PDF thành công!\nLưu tại: " + filePath, "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (HeadlessException | IOException e) {
                JOptionPane.showMessageDialog(null, "Lỗi khi xuất PDF!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void timKiemChamCongTheoNgay() {
        Date ngayChamCong = DateNgaychamcong.getDate();

        if (ngayChamCong == null) {
            JOptionPane.showMessageDialog(null, "Vui lòng chọn ngày chấm công!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String ngayCC = sdf.format(ngayChamCong);

        boolean coDuLieu = layDanhSachChamCong(ngayCC);  // Truy vấn dữ liệu

        if (coDuLieu) {
            JOptionPane.showMessageDialog(null, "Đã tìm thấy dữ liệu chấm công cho ngày: " + ngayCC, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null, "Không có dữ liệu chấm công cho ngày: " + ngayCC, "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private boolean layDanhSachChamCong(String ngayCC) {
        DefaultTableModel model = (DefaultTableModel) tblChamCong.getModel();
        model.setRowCount(0);

        String sql = "SELECT MaNhanSu, TenNhanSu, Ngay, GioVao, GioRa, SoGioLam, TangCa, CongViec, HeSoLuong, TrangThai "
                + "FROM ChamCong cc JOIN NhanSu ns ON cc.MaNhanSu = ns.MaNhanSu WHERE Ngay = ?";

        try (Connection conn = JdbcHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ngayCC);
            ResultSet rs = ps.executeQuery();

            boolean coDuLieu = false;
            while (rs.next()) {
                coDuLieu = true;
                // Lấy dữ liệu
                String maNV = rs.getString("MaNhanSu");
                String tenNV = rs.getString("TenNhanSu");
                Date ngay = rs.getDate("Ngay");
                String gioVao = rs.getString("GioVao");
                String gioRa = rs.getString("GioRa");
                float soGioLam = rs.getFloat("SoGioLam");
                float tangCa = rs.getFloat("TangCa");
                String congViec = rs.getString("CongViec");
                float heSoLuong = rs.getFloat("HeSoLuong");
                String trangThai = rs.getString("TrangThai");

                // Thêm vào bảng
                model.addRow(new Object[]{maNV, tenNV, ngay, gioVao, gioRa, soGioLam, tangCa, congViec, heSoLuong, trangThai});
            }

            return coDuLieu;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi truy vấn dữ liệu!\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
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
            JOptionPane.showMessageDialog(null, "Lỗi khi tải dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        txtGiora = new javax.swing.JTextField();
        txtGiovao = new javax.swing.JTextField();
        btnTailaichamcong = new javax.swing.JButton();
        btnTimKiem = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        btnXoachamcong = new javax.swing.JButton();
        cbxManhanvien = new javax.swing.JComboBox<>();
        btnSuachamcong = new javax.swing.JButton();
        btnChamcong = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblChamCong = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        txtSogiotangca = new javax.swing.JTextField();
        txtSogiolam = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtCongViec = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnXuatPDF = new javax.swing.JButton();
        btnTinhgiolam = new javax.swing.JButton();
        txtHesoluong = new javax.swing.JTextField();
        cbxTrangthai = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        btnnghiphep = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setMinimumSize(new java.awt.Dimension(1978, 870));
        setPreferredSize(new java.awt.Dimension(1978, 870));
        setRequestFocusEnabled(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Quản lý Chấm Công");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 0, -1, -1));
        getContentPane().add(txtGiora, new org.netbeans.lib.awtextra.AbsoluteConstraints(1008, 67, 159, -1));
        getContentPane().add(txtGiovao, new org.netbeans.lib.awtextra.AbsoluteConstraints(758, 67, 160, -1));

        btnTailaichamcong.setText("Làm Mới");
        btnTailaichamcong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTailaichamcongActionPerformed(evt);
            }
        });
        getContentPane().add(btnTailaichamcong, new org.netbeans.lib.awtextra.AbsoluteConstraints(1170, 170, -1, -1));

        btnTimKiem.setText("Tìm Kiếm Chấm Công");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });
        getContentPane().add(btnTimKiem, new org.netbeans.lib.awtextra.AbsoluteConstraints(1010, 170, -1, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(51, 51, 51));
        jLabel5.setText("Giờ ra");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(936, 67, 53, -1));

        btnXoachamcong.setText("Xóa Dữ Liệu Chấm Công");
        btnXoachamcong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoachamcongActionPerformed(evt);
            }
        });
        getContentPane().add(btnXoachamcong, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 170, -1, -1));

        cbxManhanvien.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "..." }));
        cbxManhanvien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbxManhanvienActionPerformed(evt);
            }
        });
        getContentPane().add(cbxManhanvien, new org.netbeans.lib.awtextra.AbsoluteConstraints(167, 67, 170, -1));

        btnSuachamcong.setText("Sửa Dữ Liệu Chấm Công ");
        btnSuachamcong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuachamcongActionPerformed(evt);
            }
        });
        getContentPane().add(btnSuachamcong, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 170, -1, -1));

        btnChamcong.setText("Chấm Công");
        btnChamcong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChamcongActionPerformed(evt);
            }
        });
        getContentPane().add(btnChamcong, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 170, -1, -1));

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
                false, false, false, false, false, false, false, false, false, false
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

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 210, 1230, 620));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(51, 51, 51));
        jLabel6.setText("Ngày chấm công");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(355, 67, -1, -1));
        getContentPane().add(txtSogiotangca, new org.netbeans.lib.awtextra.AbsoluteConstraints(167, 107, 170, -1));
        getContentPane().add(txtSogiolam, new org.netbeans.lib.awtextra.AbsoluteConstraints(1012, 107, 155, -1));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(51, 51, 51));
        jLabel10.setText("Số giờ làm ");
        getContentPane().add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(932, 107, -1, -1));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(51, 51, 51));
        jLabel9.setText("Hệ số lương");
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(673, 107, -1, -1));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(51, 51, 51));
        jLabel8.setText("Số giờ tăng ca");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(45, 107, -1, -1));

        txtCongViec.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCongViecActionPerformed(evt);
            }
        });
        getContentPane().add(txtCongViec, new org.netbeans.lib.awtextra.AbsoluteConstraints(487, 107, 160, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 51, 51));
        jLabel4.setText("Giờ Vào");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(673, 67, -1, -1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(51, 51, 51));
        jLabel7.setText("Công việc ");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(355, 107, -1, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 3, 15)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(51, 51, 51));
        jLabel3.setText("Mã Nhân Viên");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(45, 67, -1, -1));

        btnXuatPDF.setText("Xuất Dữ Liệu");
        btnXuatPDF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXuatPDFActionPerformed(evt);
            }
        });
        getContentPane().add(btnXuatPDF, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 170, -1, -1));

        btnTinhgiolam.setText("Tính Tổng Giờ Làm");
        btnTinhgiolam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTinhgiolamActionPerformed(evt);
            }
        });
        getContentPane().add(btnTinhgiolam, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 170, -1, -1));
        getContentPane().add(txtHesoluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 107, 160, -1));

        getContentPane().add(cbxTrangthai, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 140, 170, -1));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("Trạng thái");
        getContentPane().add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 140, -1, -1));

        btnnghiphep.setText("Đăng kí nghỉ phép");
        btnnghiphep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnnghiphepActionPerformed(evt);
            }
        });
        getContentPane().add(btnnghiphep, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 170, -1, -1));

        getAccessibleContext().setAccessibleDescription("");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTailaichamcongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTailaichamcongActionPerformed
        btnTailaichamcong.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lamMoiForm();
            }
        });
    }//GEN-LAST:event_btnTailaichamcongActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        timKiemChamCongTheoNgay();
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void btnXoachamcongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoachamcongActionPerformed
        try {
            // ✅ Kiểm tra xem có chọn dòng nào chưa
            int selectedRow = tblChamCong.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(null, "Vui lòng chọn một dòng để xóa!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ✅ Lấy mã nhân sự từ bảng (Giả sử maNhanSu ở cột 0)
            String maNhanSu = (String) tblChamCong.getValueAt(selectedRow, 0); // Lấy giá trị của cột 0 là mã nhân sự

            // ✅ Hỏi xác nhận trước khi xóa
            int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc muốn xóa bản ghi này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            // ✅ Gọi phương thức xóa trong DAO
            ChamCongDAO dao = new ChamCongDAO(JdbcHelper.getConnection());
            boolean deleted = dao.xoaChamCong(maNhanSu); // Truyền đúng mã nhân sự

            if (deleted) {
                JOptionPane.showMessageDialog(null, "Xóa thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                // loadDataToTable(); // Gọi lại phương thức để cập nhật bảng
            } else {
                JOptionPane.showMessageDialog(null, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

        } catch (HeadlessException | SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi xóa dữ liệu!" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnXoachamcongActionPerformed

    private void cbxManhanvienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxManhanvienActionPerformed

    }//GEN-LAST:event_cbxManhanvienActionPerformed

    private void btnSuachamcongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuachamcongActionPerformed
        suaChamCong();
    }//GEN-LAST:event_btnSuachamcongActionPerformed

    private void btnChamcongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChamcongActionPerformed
        chamCong();
    }//GEN-LAST:event_btnChamcongActionPerformed

    private void tblChamCongAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblChamCongAncestorAdded
        //fillTableChamCong();
    }//GEN-LAST:event_tblChamCongAncestorAdded

    private void tblChamCongMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblChamCongMouseClicked
        int index = tblChamCong.getSelectedRow(); // Lấy chỉ số dòng được chọn
        if (index >= 0) {
            showSelectedChamCongData(index); // Hiển thị dữ liệu lên các ô nhập liệu
        }
    }//GEN-LAST:event_tblChamCongMouseClicked

    private void btnXuatPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatPDFActionPerformed
        exportPDF();
    }//GEN-LAST:event_btnXuatPDFActionPerformed

    private void btnTinhgiolamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTinhgiolamActionPerformed
        try {
            // ✅ Kiểm tra ngày chấm công có được chọn không
            if (DateNgaychamcong.getDate() == null) {
                JOptionPane.showMessageDialog(null, "Vui lòng chọn ngày chấm công!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(null, "Vui lòng chọn mã nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String maNVStr = selectedNV.toString().trim(); // Lấy chuỗi "NV001-Nguyễn Văn An"

            // ✅ Tách lấy mã nhân viên (NV001)
            String[] parts = maNVStr.split("-");
            if (parts.length == 0) {
                JOptionPane.showMessageDialog(null, "Mã nhân viên không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String maNV = parts[0].trim(); // Lấy "NV001"

            // ✅ Gọi phương thức tính tổng giờ làm
            ChamCongDAO dao = new ChamCongDAO(JdbcHelper.getConnection());
            float tongGioLam = dao.tinhTongGioLamThang(maNV, thang, nam); // Sử dụng tháng và năm đã lấy được

            // ✅ Hiển thị kết quả
            JOptionPane.showMessageDialog(null, "Tổng số giờ làm của nhân viên " + maNV + " vào ngày " + ngayCC + " là: " + tongGioLam + " giờ");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi tính tổng giờ làm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTinhgiolamActionPerformed

    private void txtCongViecActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCongViecActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCongViecActionPerformed

    private void btnnghiphepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnnghiphepActionPerformed
        DangKyNghiPhep_Form dknn = new DangKyNghiPhep_Form();
        dknn.setVisible(true);
    }//GEN-LAST:event_btnnghiphepActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChamcong;
    private javax.swing.JButton btnSuachamcong;
    private javax.swing.JButton btnTailaichamcong;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnTinhgiolam;
    private javax.swing.JButton btnXoachamcong;
    private javax.swing.JButton btnXuatPDF;
    private javax.swing.JButton btnnghiphep;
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
    private javax.swing.JTable tblChamCong;
    private javax.swing.JTextField txtCongViec;
    private javax.swing.JTextField txtGiora;
    private javax.swing.JTextField txtGiovao;
    private javax.swing.JTextField txtHesoluong;
    private javax.swing.JTextField txtSogiolam;
    private javax.swing.JTextField txtSogiotangca;
    // End of variables declaration//GEN-END:variables
}
