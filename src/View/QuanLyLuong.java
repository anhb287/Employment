
package View;

import DAO.LuongDAO;
import JdbcHelper.JdbcHelper;
import java.awt.HeadlessException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

// Import iText cho PDF
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;


public class QuanLyLuong extends javax.swing.JFrame {

    public QuanLyLuong() {
        initComponents();
        loadLuongToTable();
    }

private void loadLuongToTable() {
    try {
        boolean hasData;
        DefaultTableModel model;
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        try (Connection conn = JdbcHelper.getConnection()) {
            String sql = "SELECT ns.MaNhanSu, ns.TenNhanSu, "
                    + "l.ThangLuong, "
                    + "l.SoNgayLam, "
                    + "CONCAT(COALESCE(FORMAT(l.TongGioTangCa, 2), '0.00'), ' giờ') AS TongGioTangCa, "
                    + "l.HeSoLuong, l.TongLuong "
                    + "FROM luong l "
                    + "JOIN nhansu ns ON l.MaNhanSu = ns.MaNhanSu "
                    + "ORDER BY ns.MaNhanSu ASC";

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                hasData = false;
                System.out.println("Dữ liệu từ database:");

                String[] columnNames = {"Mã Nhân Sự", "Tên Nhân Sự", "Tháng", "Số Ngày Làm", "Tổng Giờ Tăng Ca", "Hệ Số Lương", "Tổng Lương"};
                model = new DefaultTableModel(columnNames, 0);

                while (rs.next()) {
                    hasData = true;

                    String maNhanSu = rs.getString("MaNhanSu");
                    String tenNhanSu = rs.getString("TenNhanSu");
                    String thangLuong = rs.getString("ThangLuong");
                    System.out.println("Tháng Lương: " + thangLuong);  // In để kiểm tra

                    int soNgayLam = rs.getInt("SoNgayLam");
                    String tongGioTangCa = rs.getString("TongGioTangCa");
                    if (tongGioTangCa == null) {
                        tongGioTangCa = "0.00 giờ";  // Nếu không có giá trị, thay thế bằng "0.00 giờ"
                    }

                    float heSoLuong = rs.getFloat("HeSoLuong");
                    float tongLuong = rs.getFloat("TongLuong");
                    String tongLuongVND = currencyFormat.format(tongLuong);

                    Object[] rowData = {maNhanSu, tenNhanSu, thangLuong, soNgayLam, tongGioTangCa, heSoLuong, tongLuongVND};
                    model.addRow(rowData);
                }
            }
        }

        if (hasData) {
            tblLuong.setModel(model);  // Cập nhật bảng với dữ liệu
        } else {
            JOptionPane.showMessageDialog(null, "Không có dữ liệu lương!");
        }
    } catch (HeadlessException | SQLException e) {
        JOptionPane.showMessageDialog(null, "Lỗi khi tải dữ liệu lương!");
        e.printStackTrace();
    }
}


private void exportBillToPDF() {
    try {
        // 1. Hộp thoại chọn nơi lưu file
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn nơi lưu file PDF");
        fileChooser.setSelectedFile(new File("Luong_Bill.pdf"));

        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection != JFileChooser.APPROVE_OPTION) {
            return; // Người dùng bấm hủy
        }

        String filePath = fileChooser.getSelectedFile().getAbsolutePath();
        if (!filePath.endsWith(".pdf")) {
            filePath += ".pdf"; // Đảm bảo đuôi file là .pdf
        }

        // 2. Hộp thoại chọn nhân sự
        String maNhanSu = JOptionPane.showInputDialog(null, "Nhập Mã Nhân Sự cần xuất bill:");
        if (maNhanSu == null || maNhanSu.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Mã Nhân Sự không hợp lệ!");
            return;
        }

        // 3. Kết nối cơ sở dữ liệu và truy vấn thông tin lương
        String sql = "SELECT ns.MaNhanSu, ns.TenNhanSu, "
           + "l.ThangLuong, "
           + "l.SoNgayLam, "
           + "CONCAT(COALESCE(FORMAT(l.TongGioTangCa, 2), '0.00'), ' giờ') AS TongGioTangCa, "
           + "l.HeSoLuong, l.TongLuong "
           + "FROM luong l "
           + "JOIN nhansu ns ON l.MaNhanSu = ns.MaNhanSu "
           + "WHERE l.MaNhanSu = ?";


        try (Connection conn = JdbcHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanSu);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // 4. Xuất file PDF
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(filePath));
                document.open();

                // 5. Định dạng font chữ Tiếng Việt
                BaseFont baseFont = BaseFont.createFont("C:/Windows/Fonts/arial.ttf", BaseFont.IDENTITY_H, true);
                Font titleFont = new Font(baseFont, 18, Font.BOLD);
                Font textFont = new Font(baseFont, 12);

                // 6. Tiêu đề
                Paragraph title = new Paragraph("BẢNG LƯƠNG NHÂN SỰ\n", titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                document.add(title);
                document.add(new Paragraph(" ")); // Dòng trống

                // 7. Thông tin nhân sự
                document.add(new Paragraph("Mã Nhân Sự: " + rs.getString("MaNhanSu"), textFont));
                document.add(new Paragraph("Tên Nhân Sự: " + rs.getString("TenNhanSu"), textFont));
                
                // Kiểm tra nếu tháng là null thì gán giá trị mặc định
                String thangLuong = rs.getString("ThangLuong");
                if (thangLuong == null) {
                    thangLuong = "Không có thông tin tháng";  // Gán giá trị mặc định
                }
                document.add(new Paragraph("Tháng: " + thangLuong, textFont));
                document.add(new Paragraph(" ", textFont)); // Dòng trống

                // 8. Tạo bảng
                PdfPTable table = new PdfPTable(4);
                table.setWidthPercentage(100);
                float[] columnWidths = {3, 3, 3, 4}; // Tỷ lệ cột
                table.setWidths(columnWidths);

                // 9. Header
                String[] headers = {"Số Ngày Làm", "Tổng Giờ Tăng Ca", "Hệ Số Lương", "Tổng Lương"};
                for (String header : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(header, textFont));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    table.addCell(cell);
                }

                // 10. Dữ liệu nhân sự
                table.addCell(new Phrase(rs.getString("SoNgayLam"), textFont));
                table.addCell(new Phrase(rs.getString("TongGioTangCa"), textFont));
                table.addCell(new Phrase(String.valueOf(rs.getFloat("HeSoLuong")), textFont));
                table.addCell(new Phrase(NumberFormat.getCurrencyInstance(new Locale("vi", "VN")).format(rs.getFloat("TongLuong")), textFont));

                document.add(table);
                document.close();

                JOptionPane.showMessageDialog(null, "Xuất PDF thành công: " + filePath);
            } else {
                JOptionPane.showMessageDialog(null, "Không tìm thấy Mã Nhân Sự: " + maNhanSu);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi truy vấn cơ sở dữ liệu: " + e.getMessage());
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Lỗi khi xuất PDF: " + e.getMessage());
    }
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblLuong = new javax.swing.JTable();
        btnTaiDuLieu = new javax.swing.JButton();
        btnXuatPDF = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Quản Lý Lương");

        tblLuong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã Nhân Sự", "Tên Nhân Sự", "Tháng", "Số Ngày Làm", "Tổng Giờ Tăng Ca", "Hệ Số Lương", "Tổng Lương"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblLuong);

        btnTaiDuLieu.setText("Tải dữ liệu");
        btnTaiDuLieu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiDuLieuActionPerformed(evt);
            }
        });

        btnXuatPDF.setText("Xuất PDF");
        btnXuatPDF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXuatPDFActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGap(284, 284, 284)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(148, 148, 148)
                .addComponent(btnTaiDuLieu)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 247, Short.MAX_VALUE)
                .addComponent(btnXuatPDF)
                .addGap(183, 183, 183))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(37, 37, 37)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTaiDuLieu)
                    .addComponent(btnXuatPDF))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 265, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTaiDuLieuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiDuLieuActionPerformed
        loadLuongToTable();
    }//GEN-LAST:event_btnTaiDuLieuActionPerformed

    private void btnXuatPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatPDFActionPerformed
        exportBillToPDF();
    }//GEN-LAST:event_btnXuatPDFActionPerformed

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
            java.util.logging.Logger.getLogger(QuanLyLuong.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(QuanLyLuong.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(QuanLyLuong.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(QuanLyLuong.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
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
            new QuanLyLuong().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTaiDuLieu;
    private javax.swing.JButton btnXuatPDF;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblLuong;
    // End of variables declaration//GEN-END:variables
}
