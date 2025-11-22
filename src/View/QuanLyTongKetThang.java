
package View;

import DAO.LuongDAO;
import DAO.TongKetThangDAO;
import JdbcHelper.JdbcHelper;
import java.awt.HeadlessException;
import java.sql.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class QuanLyTongKetThang extends javax.swing.JFrame {
    private String selectedMaNhanSu; 
    public QuanLyTongKetThang() throws SQLException {
        initComponents();
        loadTongKetThangData();
    }
 // Hàm tải dữ liệu tổng kết tháng từ cơ sở dữ liệu
    private void loadTongKetThangData() {
        DefaultTableModel model = (DefaultTableModel) tblTongKetThang.getModel();
        model.setRowCount(0); // Xóa dữ liệu cũ

        try (Connection conn = JdbcHelper.getConnection()) {
            String sql = "SELECT t.MaNhanSu, n.TenNhanSu, t.ThangLuong, t.TongNgayLam, "
                    + "COALESCE((SELECT SUM(c.SoGioLam) FROM ChamCong c WHERE c.MaNhanSu = t.MaNhanSu AND MONTH(c.Ngay) = MONTH(t.ThangLuong)), 0) AS TongGioLam, "
                    + "COALESCE(t.HeSoLuong, 0) AS HeSoLuong, "
                    + "COALESCE(t.LuongCoBan, 0) AS LuongCoBan, "
                    + "COALESCE(t.LuongTangCa, 0) AS LuongTangCa, "
                    + "COALESCE(t.LuongNgayLe, 0) AS LuongNgayLe "
                    + "FROM TongKetThang t "
                    + "JOIN NhanSu n ON t.MaNhanSu = n.MaNhanSu "
                    + "ORDER BY t.MaNhanSu ASC";

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                DecimalFormat df = new DecimalFormat("#,### VND");
                while (rs.next()) {
                    // Tính tổng lương tại đây
                    double luongCoBan = rs.getDouble("LuongCoBan");
                    double luongTangCa = rs.getDouble("LuongTangCa");
                    double luongNgayLe = rs.getDouble("LuongNgayLe");
                    int soNgayLam = rs.getInt("TongNgayLam");
                    double tongLuong = (soNgayLam * luongCoBan) + (luongTangCa) + (luongNgayLe); // Tính tổng lương

                    // Chuyển đổi ThangLuong từ String nếu cần thiết
                    String thangLuong = rs.getString("ThangLuong"); // Lấy trực tiếp giá trị ThangLuong là String

                    // Tạo dòng dữ liệu mới
                    Object[] row = {
                        rs.getString("MaNhanSu"),
                        rs.getString("TenNhanSu"),
                        thangLuong != null ? thangLuong : "",  // Hiển thị ThangLuong
                        rs.getInt("TongNgayLam"),
                        rs.getDouble("TongGioLam"),
                        rs.getDouble("HeSoLuong"),
                        df.format(luongCoBan), // Hiển thị lương cơ bản dạng tiền tệ
                        df.format(luongTangCa), // Hiển thị lương tăng ca
                        df.format(luongNgayLe), // Hiển thị lương ngày lễ
                        "" // Ẩn cột Tổng Lương ban đầu
                    };
                    model.addRow(row);
                }

                // Ẩn cột "Tổng lương"
                tblTongKetThang.getColumnModel().getColumn(9).setMinWidth(0);
                tblTongKetThang.getColumnModel().getColumn(9).setMaxWidth(0);
                tblTongKetThang.getColumnModel().getColumn(9).setWidth(0);

            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi tải dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


       // Hàm chuyển đổi chuỗi tiền tệ
    private float parseCurrency(String value) {
        try {
            if (value == null || value.trim().isEmpty()) {
                return 0;
            }
            // Loại bỏ các ký tự không phải là số, chỉ giữ lại số và dấu phân cách thập phân
            value = value.replaceAll("[^0-9.]", "").trim();
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 0; // Tránh lỗi khi parse số
        }
    }
    
private void TinhLuong() {
    DefaultTableModel model = (DefaultTableModel) tblTongKetThang.getModel();

    // Duyệt qua từng dòng trong bảng để tính lương
    for (int row = 0; row < model.getRowCount(); row++) {
        double luongCoBan = parseCurrency((String) model.getValueAt(row, 6)); // Cột Lương cơ bản
        double luongTangCa = parseCurrency((String) model.getValueAt(row, 7)); // Cột Lương tăng ca
        double luongNgayLe = parseCurrency((String) model.getValueAt(row, 8)); // Cột Lương ngày lễ
        int soNgayLam = (int) model.getValueAt(row, 3); // Cột Số ngày làm

        // Tính tổng lương
        double tongLuong = (soNgayLam * luongCoBan) + luongTangCa + luongNgayLe;

        // Format tổng lương với VND
        String tongLuongFormatted = formatCurrency(tongLuong) + " VND";

        // Cập nhật giá trị vào cột "Tổng lương"
        model.setValueAt(tongLuongFormatted, row, 9); // Cột 9 là "Tổng lương"

        // Tùy chỉnh hiển thị cột Tổng lương nếu cần
        tblTongKetThang.getColumnModel().getColumn(9).setMinWidth(100);
        tblTongKetThang.getColumnModel().getColumn(9).setMaxWidth(200);
        tblTongKetThang.getColumnModel().getColumn(9).setPreferredWidth(150);
    }

    // Hiển thị thông báo tính lương thành công
    JOptionPane.showMessageDialog(null, "Tính lương thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);

    // Hỏi người dùng có muốn chuyển sang form lương không
    int option = JOptionPane.showConfirmDialog(null, "Bạn có muốn chuyển sang form lương?", "Chuyển form", JOptionPane.YES_NO_OPTION);

    if (option == JOptionPane.YES_OPTION) {
        confirmLuong();
    }
}

    
// Hàm mở form lương (JFrame chứa JPanel QuanLyLuong)
private void confirmLuong() {
    int option = JOptionPane.showConfirmDialog(null,
            "Bạn có muốn chuyển sang bảng lương không?",
            "Chuyển sang lương",
            JOptionPane.YES_NO_OPTION);

    if (option == JOptionPane.YES_OPTION) {
        QuanLyLuong formLuong = new QuanLyLuong();
        formLuong.setVisible(true);
        this.setVisible(false);
    }
}





// Hàm format tiền tệ
private String formatCurrency(double amount) {
    java.text.DecimalFormat df = new java.text.DecimalFormat("#,###.##");
    return df.format(amount);
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tblTongKetThang = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        btnTinhLuong = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                formMouseClicked(evt);
            }
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        tblTongKetThang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã Nhân Sự ", "Tên Nhân Sự", "Tháng ", "Tổng Ngày Làm", "Tổng Số Giờ Tăng Ca ", "Hệ Số Lương", "Lương Cơ Bản ", "Lương Tăng Ca ", "Lương Ngày Lễ", "Tổng Lương"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblTongKetThang);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Quản Lý Tổng Kết Tháng");

        btnTinhLuong.setText("Tính Lương");
        btnTinhLuong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTinhLuongActionPerformed(evt);
            }
        });

        btnLamMoi.setText("Làm Mới");
        btnLamMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(370, 370, 370))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTinhLuong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLamMoi))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1059, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 44, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTinhLuong)
                    .addComponent(btnLamMoi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        loadTongKetThangData();
    }//GEN-LAST:event_formWindowOpened

    private void btnTinhLuongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTinhLuongActionPerformed
       TinhLuong();

    }//GEN-LAST:event_btnTinhLuongActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        loadTongKetThangData();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    private void formMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMouseClicked
       // Lấy chỉ số hàng được chọn
    int row = tblTongKetThang.getSelectedRow();
    if (row != -1) {
        // Lấy mã nhân viên từ cột đầu tiên của hàng đã chọn
        selectedMaNhanSu = tblTongKetThang.getValueAt(row, 0).toString();
        // Cập nhật mã nhân viên đã chọn vào một JTextField nếu cần
        // txtMaNhanSu.setText(selectedMaNhanSu);  // (Thêm nếu cần gán vào JTextField)
    }
    }//GEN-LAST:event_formMouseClicked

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
            java.util.logging.Logger.getLogger(QuanLyTongKetThang.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(QuanLyTongKetThang.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(QuanLyTongKetThang.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(QuanLyTongKetThang.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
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
            try {
                new QuanLyTongKetThang().setVisible(true);
            } catch (SQLException ex) {
                Logger.getLogger(QuanLyTongKetThang.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnTinhLuong;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblTongKetThang;
    // End of variables declaration//GEN-END:variables
}
