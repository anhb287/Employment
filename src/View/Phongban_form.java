
package View;

import JdbcHelper.JdbcHelper;
import java.awt.Font;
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
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import javax.swing.table.DefaultTableModel;

public class Phongban_form extends javax.swing.JInternalFrame {
    private final HashMap<String, Integer> phongBanMap = new HashMap<>();
    private int highlightedRowPB = -1;

    
    
    public Phongban_form() {
        initComponents();
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        BasicInternalFrameUI ui = (BasicInternalFrameUI) this.getUI();
        ui.setNorthPane(null);
        fillTablePhongBan();
        
    }
          // Phần fillTable của bảng phòng bann !!!
     private void fillTablePhongBan() {
    DefaultTableModel model = (DefaultTableModel) tblPhongBan.getModel();
    model.setRowCount(0); // Xóa dữ liệu cũ
    String sql = "SELECT MaPhongBan, TenPhongBan FROM phongban";
    try {
        Connection conn = JdbcHelper.getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rs = pstm.executeQuery();

        while (rs.next()) {
            Object[] rowData = {
                rs.getInt("MaPhongBan"),
                rs.getString("TenPhongBan"),
            };
            model.addRow(rowData);
        }

        rs.close();
        pstm.close();
        conn.close();

        // Chọn dòng đầu tiên nếu có dữ liệu
        if (tblPhongBan.getRowCount() > 0) {
            tblPhongBan.setRowSelectionInterval(0, 0);
            fillToTablePhongBan(0);
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu phòng ban!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

    public void fillToTablePhongBan(int index) {
    if (index != -1) { // Kiểm tra xem có dòng nào được chọn không
        txtMaPB.setText(tblPhongBan.getValueAt(index, 0).toString());
        txtTenPB.setText(tblPhongBan.getValueAt(index, 1).toString());
    }
}
private void highlightRowByThemPB(String tenPhongBan) {
    boolean found = false;

    for (int i = 0; i < tblPhongBan.getRowCount(); i++) {
        String tenPBInTable = String.valueOf(tblPhongBan.getValueAt(i, 1)).trim(); // Cột tên phòng ban

        if (tenPBInTable.equalsIgnoreCase(tenPhongBan.trim())) {
            tblPhongBan.setRowSelectionInterval(i, i); // Chọn dòng
            tblPhongBan.scrollRectToVisible(tblPhongBan.getCellRect(i, 0, true)); // Cuộn đến dòng
            highlightedRowPB = i; // Ghi nhớ dòng để highlight (nếu bạn có vẽ màu custom)
            found = true;
            break;
        }
    }

    if (!found) {
        JOptionPane.showMessageDialog(null, "Không tìm thấy tên phòng ban: " + tenPhongBan);
    }

    tblPhongBan.repaint(); // Vẽ lại bảng
    tblPhongBan.requestFocus(); // Focus bảng
}



     
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtTenPB = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtMaPB = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPhongBan = new javax.swing.JTable();
        btnXoaPB = new javax.swing.JButton();
        btnTimKiem = new javax.swing.JButton();
        btnLocNVPB = new javax.swing.JButton();
        btnThem = new javax.swing.JButton();
        btnLammoi = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(1978, 870));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtTenPB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTenPBActionPerformed(evt);
            }
        });
        getContentPane().add(txtTenPB, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 60, 210, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setText("Quản Lý Phòng Ban");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 0, -1, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Mã phòng ban");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 60, -1, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Tên phòng ban");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 60, -1, -1));

        txtMaPB.setEditable(false);
        txtMaPB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaPBActionPerformed(evt);
            }
        });
        getContentPane().add(txtMaPB, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 60, 210, -1));

        tblPhongBan.setFont(new java.awt.Font("Segoe UI", 2, 14)); // NOI18N
        tblPhongBan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Mã phòng ban	", "Tên phòng ban	"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPhongBan.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tblPhongBanAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        tblPhongBan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPhongBanMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblPhongBan);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 156, 1250, 670));

        btnXoaPB.setText("Xóa Phòng Ban");
        btnXoaPB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaPBActionPerformed(evt);
            }
        });
        getContentPane().add(btnXoaPB, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 90, 120, -1));

        btnTimKiem.setText("Tìm kiếm");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });
        getContentPane().add(btnTimKiem, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 90, 100, -1));

        btnLocNVPB.setText("Xem Nhân Viên");
        btnLocNVPB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLocNVPBActionPerformed(evt);
            }
        });
        getContentPane().add(btnLocNVPB, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 90, 210, -1));

        btnThem.setText("Thêm Phòng Ban");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });
        getContentPane().add(btnThem, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 90, -1, -1));

        btnLammoi.setText("Làm Mới");
        btnLammoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLammoiActionPerformed(evt);
            }
        });
        getContentPane().add(btnLammoi, new org.netbeans.lib.awtextra.AbsoluteConstraints(939, 90, 100, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTenPBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTenPBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTenPBActionPerformed

    private void txtMaPBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaPBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaPBActionPerformed

    private void tblPhongBanAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblPhongBanAncestorAdded
        fillTablePhongBan();
    }//GEN-LAST:event_tblPhongBanAncestorAdded

    private void tblPhongBanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPhongBanMouseClicked
        int index = tblPhongBan.getSelectedRow();
        fillToTablePhongBan(index);
    }//GEN-LAST:event_tblPhongBanMouseClicked

    private void btnXoaPBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaPBActionPerformed
     int selectedRow = tblPhongBan.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(null, "Vui lòng chọn phòng ban để xóa!");
        return;
    }

    String tenPhongBan = (String) tblPhongBan.getValueAt(selectedRow, 1); // Lấy tên phòng ban

    int confirm = JOptionPane.showConfirmDialog(null,
            "Bạn có chắc chắn muốn xóa phòng ban: " + tenPhongBan + "?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) return;

    String sql = "DELETE FROM PhongBan WHERE TenPhongBan = ?";

    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement pstm = conn.prepareStatement(sql)) {

        pstm.setString(1, tenPhongBan);
        int rows = pstm.executeUpdate();

        if (rows > 0) {
            fillTablePhongBan(); // Cập nhật lại bảng sau khi xóa
            JOptionPane.showMessageDialog(null, "Xóa phòng ban thành công!");
            
        } else {
            JOptionPane.showMessageDialog(null, "Không tìm thấy phòng ban để xóa!");
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Lỗi khi xóa phòng ban: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnXoaPBActionPerformed

    private void btnLocNVPBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLocNVPBActionPerformed
      int selectedRow = tblPhongBan.getSelectedRow();
if (selectedRow == -1) {
    JOptionPane.showMessageDialog(null, "Vui lòng chọn phòng ban để thống kê!");
    return;
}

int maPhongBan = (int) tblPhongBan.getValueAt(selectedRow, 0);
String sql = "SELECT MaNhanSu, TenNhanSu FROM NhanSu WHERE MaPhongBan = ?";
StringBuilder danhSachNhanVien = new StringBuilder("Danh sách nhân viên:\n");

try (Connection conn = JdbcHelper.getConnection();
     PreparedStatement pstm = conn.prepareStatement(sql)) {

    pstm.setInt(1, maPhongBan);
    ResultSet rs = pstm.executeQuery();

    while (rs.next()) {
        danhSachNhanVien.append("- ")
            .append(rs.getString("MaNhanSu"))
            .append(" - ")
            .append(rs.getString("TenNhanSu"))
            .append("\n");
    }

    if (danhSachNhanVien.toString().equals("Danh sách nhân viên:\n")) {
        JOptionPane.showMessageDialog(null, "Không có nhân viên nào trong phòng ban này!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    } else {
        JTextArea textArea = new JTextArea(danhSachNhanVien.toString());
        textArea.setFont(new Font("Arial", Font.PLAIN, 16)); // chỉnh size tại đây
        textArea.setEditable(false);
        textArea.setOpaque(false);

        JOptionPane.showMessageDialog(null, textArea, "Thống kê nhân viên", JOptionPane.INFORMATION_MESSAGE);
    }

} catch (SQLException e) {
    JOptionPane.showMessageDialog(null, "Lỗi thống kê nhân viên: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }//GEN-LAST:event_btnLocNVPBActionPerformed

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        String tenPB = txtTenPB.getText().trim();

        if (tenPB.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập tên phòng ban!");
            return;
        }

        String sql = "INSERT INTO PhongBan (TenPhongBan) VALUES (?)";

        try (Connection conn = JdbcHelper.getConnection();
            PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, tenPB);
            int rows = pstm.executeUpdate();

            if (rows > 0) {
                fillTablePhongBan(); // làm mới lại bảng
                highlightRowByThemPB(String.valueOf(tenPB));
                JOptionPane.showMessageDialog(null, "Thêm phòng ban thành công!");
                
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi thêm phòng ban: " + e.getMessage());
        }

    }//GEN-LAST:event_btnThemActionPerformed

    private void btnLammoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLammoiActionPerformed
       txtMaPB.setText("");
       txtTenPB.setText("");
    }//GEN-LAST:event_btnLammoiActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        String tuKhoa = txtTenPB.getText().trim();

        if (tuKhoa.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập từ khóa để tìm kiếm tên phòng ban!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean found = false;
        int viTriDauTien = -1;
        int maPhongBanTimThay = -1;
        String tenPhongBanTimThay = "";
        int soLuongNhanVien = 0;

        for (int i = 0; i < tblPhongBan.getRowCount(); i++) {
            String tenPB = String.valueOf(tblPhongBan.getValueAt(i, 1)).trim();

            if (tenPB.toLowerCase().contains(tuKhoa.toLowerCase())) {
                viTriDauTien = i;
                tenPhongBanTimThay = tenPB;
                maPhongBanTimThay = Integer.parseInt(String.valueOf(tblPhongBan.getValueAt(i, 0))); // Lấy mã PB để truy vấn NV
                found = true;
                break; // Chỉ lấy kết quả đầu tiên
            }
        }

        if (found) {
            // Truy vấn số lượng nhân viên
            String sql = "SELECT COUNT(*) FROM NhanSu WHERE MaPhongBan = ?";
            try (Connection conn = JdbcHelper.getConnection();
                 PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, maPhongBanTimThay);
                ResultSet rs = pstm.executeQuery();
                if (rs.next()) {
                    soLuongNhanVien = rs.getInt(1);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Lỗi truy vấn số lượng nhân viên: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

            // Hiển thị kết quả và highlight dòng
            tblPhongBan.setRowSelectionInterval(viTriDauTien, viTriDauTien);
            tblPhongBan.scrollRectToVisible(tblPhongBan.getCellRect(viTriDauTien, 0, true));
            tblPhongBan.requestFocus();

            JOptionPane.showMessageDialog(null,
                "Đã tìm thấy phòng ban: " + tenPhongBanTimThay +
                "\nMã phòng ban: " + maPhongBanTimThay +
                "\nSố lượng nhân viên: " + soLuongNhanVien,
                "Kết quả tìm kiếm", JOptionPane.INFORMATION_MESSAGE);

        } else {
            JOptionPane.showMessageDialog(null, "Không tìm thấy phòng ban nào chứa từ khóa: \"" + tuKhoa + "\"", "Không có kết quả", JOptionPane.ERROR_MESSAGE);
        }


    }//GEN-LAST:event_btnTimKiemActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoi;
    private javax.swing.JButton btnLocNVPB;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoaPB;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblPhongBan;
    private javax.swing.JTextField txtMaPB;
    private javax.swing.JTextField txtTenPB;
    // End of variables declaration//GEN-END:variables
}
