package View;
import JdbcHelper.JdbcHelper;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.math.BigDecimal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.TableCellRenderer;


public class NgayLe_form extends javax.swing.JFrame {

    public NgayLe_form() {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Ngày Lễ");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        loadNgayLeTuDatabase();
    }
        // Format ngày chung
      private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    // Thêm ngày lễ vào database
public void them() {
    if (DateNgayLe.getDate() == null || txtArea.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Thiếu dữ liệu", JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        String dateStr = dateFormat.format(DateNgayLe.getDate());
        String note = txtArea.getText().trim();

        BigDecimal heSoLuong = new BigDecimal("2.5"); // Mặc định
        if (txtHeSoLuong != null && !txtHeSoLuong.getText().trim().isEmpty()) {
            heSoLuong = new BigDecimal(txtHeSoLuong.getText().trim());
        }

        java.sql.Date sqlDate = new java.sql.Date(DateNgayLe.getDate().getTime());

        // Thêm vào CSDL
        String sql = "INSERT INTO NgayLe (Ngay, Mota, HeSoLuong) VALUES (?, ?, ?)";
        try (java.sql.Connection conn = JdbcHelper.getConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setDate(1, sqlDate);
            pstm.setString(2, note);
            pstm.setBigDecimal(3, heSoLuong);
            pstm.executeUpdate();
        }

        // Thêm vào bảng
        DefaultTableModel model = (DefaultTableModel) tbNgayle.getModel();
        model.addRow(new Object[]{dateStr, note, heSoLuong});
        loadNgayLeTuDatabase();
        JOptionPane.showMessageDialog(this, "Thêm ngày lễ thành công!");
        resetForm();

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Hệ số lương không hợp lệ (phải là số thập phân)!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi thêm vào CSDL:\n" + e.getMessage(), "SQL Error", JOptionPane.ERROR_MESSAGE);
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi không xác định:\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}


    
public void fill(int index) {
    DefaultTableModel model = (DefaultTableModel) tbNgayle.getModel();
    if (index < 0 || index >= model.getRowCount()) {
        JOptionPane.showMessageDialog(this, "Chỉ số dòng không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    try {
        String dateStr = model.getValueAt(index, 0).toString(); // cột Ngày
        String note = model.getValueAt(index, 1).toString();    // cột Mô tả
        Object heSoObj = model.getValueAt(index, 2);            // cột Hệ số lương

        Date parsedDate = dateFormat.parse(dateStr);
        DateNgayLe.setDate(parsedDate);
        txtArea.setText(note);
        txtHeSoLuong.setText(heSoObj.toString()); //Bổ sung dòng này

        tbNgayle.setRowSelectionInterval(index, index);
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi fill dữ liệu!\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}




// Hàm sửa ngày lễ (đã cập nhật xuống CSDL)
public void Sua() {
    int selectedRow = tbNgayle.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần sửa!", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
        return;
    }

    if (DateNgayLe.getDate() == null || txtArea.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Thiếu dữ liệu", JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        String dateStr = dateFormat.format(DateNgayLe.getDate());
        String note = txtArea.getText().trim();
        BigDecimal heSoLuong = new BigDecimal("3.0"); // Hoặc lấy từ txtHeSoLuong nếu có

        // Cập nhật dữ liệu trong JTable
        DefaultTableModel model = (DefaultTableModel) tbNgayle.getModel();
        model.setValueAt(dateStr, selectedRow, 0);
        model.setValueAt(note, selectedRow, 1);
        model.setValueAt(heSoLuong, selectedRow, 2);

        // Sau khi cập nhật JTable thì cập nhật xuống CSDL
        String sql = "UPDATE NgayLe SET Mota = ?, HeSoLuong = ? WHERE Ngay = ?";
        try (java.sql.Connection conn = JdbcHelper.getConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)){
            pstm.setString(1, note);
            pstm.setBigDecimal(2, heSoLuong);
            pstm.setDate(3, new java.sql.Date(DateNgayLe.getDate().getTime()));
            pstm.executeUpdate();
        }

        JOptionPane.showMessageDialog(this, "Cập nhật ngày lễ thành công!");
        resetForm();

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Hệ số lương không hợp lệ!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật ngày lễ trong CSDL!\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi không xác định:\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}


   public void Xoa() {
    int selectedRow = tbNgayle.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần xóa!", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
    if (confirm == JOptionPane.YES_OPTION) {
        String dateStr = tbNgayle.getValueAt(selectedRow, 0).toString();

        try {
            Date parsedDate = dateFormat.parse(dateStr);
            java.sql.Date sqlDate = new java.sql.Date(parsedDate.getTime());

            String sql = "DELETE FROM NgayLe WHERE Ngay = ?";
            try (java.sql.Connection conn = JdbcHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setDate(1, sqlDate);
                ps.executeUpdate();
            }

            DefaultTableModel model = (DefaultTableModel) tbNgayle.getModel();
            model.removeRow(selectedRow);
            resetForm();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi xóa ngày lễ khỏi CSDL!\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}

public void loadNgayLeTuDatabase() {
    DefaultTableModel model = (DefaultTableModel) tbNgayle.getModel();
    model.setRowCount(0);

    String sql = "SELECT Ngay, Mota, HeSoLuong FROM NgayLe ORDER BY Ngay";

    try (java.sql.Connection conn = JdbcHelper.getConnection();
         PreparedStatement pstm = conn.prepareStatement(sql);
         ResultSet rs = pstm.executeQuery()) {

        while (rs.next()) {
            Date ngay = rs.getDate("Ngay");
            String ghiChu = rs.getString("Mota");
            BigDecimal heSoLuong = rs.getBigDecimal("HeSoLuong");

            String dateStr = (ngay != null) ? dateFormat.format(ngay) : "";
            model.addRow(new Object[]{dateStr, ghiChu, heSoLuong});
        }

        // Chia đều độ rộng cột
        tbNgayle.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int tableWidth = tbNgayle.getWidth();
        int colCount = tbNgayle.getColumnCount();
        int colWidth = tableWidth / colCount;

        for (int i = 0; i < colCount; i++) {
            TableColumn col = tbNgayle.getColumnModel().getColumn(i);
            col.setPreferredWidth(colWidth);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu ngày lễ từ CSDL:\n" + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}



// Hàm reset form
private void resetForm() {
    DateNgayLe.setDate(null);
    txtArea.setText("");
    tbNgayle.clearSelection();
}



    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        DateNgayLe = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtArea = new javax.swing.JTextArea();
        jScrollPane2 = new javax.swing.JScrollPane();
        tbNgayle = new javax.swing.JTable();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnlamMoi = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        txtHeSoLuong = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel1.setText("Ngày lễ ");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel2.setText("Mô tả");

        DateNgayLe.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel3.setText("Phân Công Làm Việc Ngày Lễ");

        txtArea.setColumns(20);
        txtArea.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtArea.setRows(5);
        jScrollPane1.setViewportView(txtArea);

        tbNgayle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tbNgayle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Ngày Lễ", "Mô Tả", "Hệ Số Lương"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tbNgayle.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tbNgayleAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        tbNgayle.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbNgayleMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tbNgayle);

        btnThem.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnThem.setText("Thêm ngày lễ");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });

        btnSua.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnSua.setText("Sửa ngày lễ");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });

        btnXoa.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnXoa.setText("Xóa ngày lễ");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });

        btnlamMoi.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnlamMoi.setText("Làm mới");
        btnlamMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnlamMoiActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 22)); // NOI18N
        jLabel4.setText("Hệ số Lương");

        txtHeSoLuong.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(26, 26, 26)
                                        .addComponent(DateNgayLe, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel4)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtHeSoLuong)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 44, Short.MAX_VALUE)
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btnlamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 412, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(308, 308, 308)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 323, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(113, 113, 113)
                                .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(DateNgayLe, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtHeSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnSua, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnlamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 376, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        them();
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        Sua();
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        Xoa();
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnlamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnlamMoiActionPerformed
        resetForm();
    }//GEN-LAST:event_btnlamMoiActionPerformed

    private void tbNgayleAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tbNgayleAncestorAdded
        loadNgayLeTuDatabase();
    }//GEN-LAST:event_tbNgayleAncestorAdded

    private void tbNgayleMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbNgayleMouseClicked
        fill(tbNgayle.getSelectedRow());
    }//GEN-LAST:event_tbNgayleMouseClicked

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
            java.util.logging.Logger.getLogger(NgayLe_form.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(NgayLe_form.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(NgayLe_form.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(NgayLe_form.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new NgayLe_form().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser DateNgayLe;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnlamMoi;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tbNgayle;
    private javax.swing.JTextArea txtArea;
    private javax.swing.JTextField txtHeSoLuong;
    // End of variables declaration//GEN-END:variables
}
