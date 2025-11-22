    package View;

import JdbcHelper.JdbcHelper;
import com.formdev.flatlaf.json.ParseException;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import javax.swing.table.DefaultTableModel;


    public class Hopdong_Form extends javax.swing.JInternalFrame {

    public Hopdong_Form() {
        initComponents();
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        BasicInternalFrameUI ui = (BasicInternalFrameUI) this.getUI();
        ui.setNorthPane(null);
        fillTableHopDongLaoDong();
    }
       // FillTable Quản lý Hợp Đồng
    private void fillTableHopDongLaoDong() {
    DefaultTableModel model = (DefaultTableModel) tblHopDong.getModel();
    model.setRowCount(0); // Xóa dữ liệu cũ

    String sql = "SELECT MaNhanSu, LoaiHopDong, NgayBatDau, NgayKetThuc FROM hopdong";

    try {
        Connection conn = JdbcHelper.getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rs = pstm.executeQuery();

        while (rs.next()) {
            Object[] rowData = {
                rs.getString("MaNhanSu"),
                rs.getString("LoaiHopDong"),
                rs.getDate("NgayBatDau"),
                rs.getDate("NgayKetThuc")
            };
            model.addRow(rowData);
        }

        rs.close();
        pstm.close();
        conn.close();

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu hợp đồng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        
    }
}
public void fillToTableHopDongLaoDong(int index) {
    if (index != -1) { // Kiểm tra xem có dòng nào được chọn không

        txtMaNhanSuHD.setText(tblHopDong.getValueAt(index, 0).toString());
        cbxLoaiHD.setSelectedItem(tblHopDong.getValueAt(index, 1).toString());
        // Chuyển đổi ngày từ bảng sang JDateChooser
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // Định dạng ngày trong bảng
            Date ngayBatDau = sdf.parse(tblHopDong.getValueAt(index, 2).toString());
            Date ngayKetThuc = sdf.parse(tblHopDong.getValueAt(index, 3).toString());

            DateNgayBD.setDate(ngayBatDau);
            DateNgayKT.setDate(ngayKetThuc);
        } catch (ParseException | java.text.ParseException ex) {
            Logger.getLogger(QuanLyHopDongLaoDong.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Lỗi chuyển đổi ngày hợp đồng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
    private void addHopDong() {
    try {
        Connection conn = JdbcHelper.getConnection();
        String sql = "INSERT INTO hopdong (MaNhanSu, LoaiHopDong, NgayBatDau, NgayKetThuc) VALUES (?, ?, ?, ?)";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, txtMaNhanSuHD.getText().trim());
        pstm.setString(2, cbxLoaiHD.getSelectedItem().toString());
        pstm.setDate(3, new java.sql.Date(DateNgayBD.getDate().getTime()));
        pstm.setDate(4, new java.sql.Date(DateNgayKT.getDate().getTime()));
        
        int rowsAffected = pstm.executeUpdate();
        if (rowsAffected > 0) {
            fillTableHopDongLaoDong();
            JOptionPane.showMessageDialog(this, "Thêm hợp đồng thành công!");
        }

        pstm.close();
        conn.close();
    } catch (SQLException | NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi thêm hợp đồng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

private void updateHopDong() {
    try {
        int selectedRow = tblHopDong.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hợp đồng để cập nhật!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int maHopDong = (int) tblHopDong.getValueAt(selectedRow, 0);

        Connection conn = JdbcHelper.getConnection();
        String sql = "UPDATE hopdong SET MaNhanSu=?, LoaiHopDong=?, NgayBatDau=?, NgayKetThuc=? WHERE MaHopDong=?";
        PreparedStatement pstm = conn.prepareStatement(sql);

        pstm.setString(1, txtMaNhanSuHD.getText().trim());
        pstm.setString(2, cbxLoaiHD.getSelectedItem().toString());
        pstm.setDate(3, new java.sql.Date(DateNgayBD.getDate().getTime()));
        pstm.setDate(4, new java.sql.Date(DateNgayKT.getDate().getTime()));
        pstm.setInt(5, maHopDong); // Sửa: cập nhật theo mã hợp đồng

        int rowsAffected = pstm.executeUpdate();
        if (rowsAffected > 0) {
            fillTableHopDongLaoDong();
            JOptionPane.showMessageDialog(this, "Cập nhật hợp đồng thành công!");
        } else {
            JOptionPane.showMessageDialog(this, "Không tìm thấy hợp đồng để cập nhật!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }

        pstm.close();
        conn.close();
    } catch (SQLException | NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật hợp đồng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

private void deleteHopDong() {
    try {
        int selectedRow = tblHopDong.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hợp đồng để xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int maHopDong = (int) tblHopDong.getValueAt(selectedRow, 0);

            Connection conn = JdbcHelper.getConnection();
            String sql = "DELETE FROM hopdong WHERE MaHopDong=?";
            PreparedStatement pstm = conn.prepareStatement(sql);
            pstm.setInt(1, maHopDong); // Sửa: xóa theo mã hợp đồng

            int rowsAffected = pstm.executeUpdate();
            if (rowsAffected > 0) {
                fillTableHopDongLaoDong();
                JOptionPane.showMessageDialog(this, "Xóa hợp đồng thành công!");

                // Reset fields
                txtMaNhanSuHD.setText("");
                cbxLoaiHD.setSelectedIndex(0);
                DateNgayBD.setDate(null);
                DateNgayKT.setDate(null);
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy hợp đồng để xóa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

            pstm.close();
            conn.close();
        }
    } catch (SQLException | NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi xóa hợp đồng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

private void reloadHopDong() {
    int confirm = JOptionPane.showConfirmDialog(this, "Bạn có muốn làm mới lại dữ liệu hợp đồng không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
    if (confirm == JOptionPane.YES_OPTION) {
        try {
            Connection conn = JdbcHelper.getConnection();
            String sql = "SELECT * FROM hopdong";
            PreparedStatement pstm = conn.prepareStatement(sql);
            ResultSet rs = pstm.executeQuery();
            DefaultTableModel model = (DefaultTableModel) tblHopDong.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("MaHopDong"),
                    rs.getString("MaNhanSu"), // Sửa lại: String
                    rs.getString("LoaiHopDong"),
                    rs.getDate("NgayBatDau"),
                    rs.getDate("NgayKetThuc")
                });
            }

            // Reset fields
            txtMaNhanSuHD.setText("");
            cbxLoaiHD.setSelectedIndex(0);
            DateNgayBD.setDate(null);
            DateNgayKT.setDate(null);

            rs.close();
            pstm.close();
            conn.close();
            JOptionPane.showMessageDialog(this, "Dữ liệu hợp đồng đã được làm mới thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải lại dữ liệu hợp đồng! Vui lòng thử lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}

private void searchHopDong() {
    String keyword = txtMaNhanSuHD.getText().trim();

    if (keyword.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa tìm kiếm!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        Connection conn = JdbcHelper.getConnection();
        String sql = "SELECT * FROM hopdong WHERE MaNhanSu LIKE ? OR LoaiHopDong LIKE ?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, "%" + keyword + "%");
        pstm.setString(2, "%" + keyword + "%");

        ResultSet rs = pstm.executeQuery();
        DefaultTableModel model = (DefaultTableModel) tblHopDong.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("MaHopDong"),
                rs.getString("MaNhanSu"), // Sửa lại: String
                rs.getString("LoaiHopDong"),
                rs.getDate("NgayBatDau"),
                rs.getDate("NgayKetThuc")
            });
        }

        rs.close();
        pstm.close();
        conn.close();

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy hợp đồng nào!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm hợp đồng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

  

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel24 = new javax.swing.JLabel();
        txtMaNhanSuHD = new javax.swing.JTextField();
        btnThemHD = new javax.swing.JButton();
        btnSuaHD = new javax.swing.JButton();
        jLabel25 = new javax.swing.JLabel();
        cbxLoaiHD = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblHopDong = new javax.swing.JTable();
        btnTailai = new javax.swing.JButton();
        jLabel26 = new javax.swing.JLabel();
        DateNgayBD = new com.toedter.calendar.JDateChooser();
        jLabel55 = new javax.swing.JLabel();
        DateNgayKT = new com.toedter.calendar.JDateChooser();
        btnXoaHD = new javax.swing.JButton();
        btnTimKiem = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setMinimumSize(new java.awt.Dimension(1978, 870));
        setPreferredSize(new java.awt.Dimension(1978, 870));

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel24.setText("Mã Nhân Sự");

        txtMaNhanSuHD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaNhanSuHDActionPerformed(evt);
            }
        });

        btnThemHD.setText("Thêm");
        btnThemHD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemHDActionPerformed(evt);
            }
        });

        btnSuaHD.setText("sửa");
        btnSuaHD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaHDActionPerformed(evt);
            }
        });

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel25.setText("Loại hợp đồng\t");

        cbxLoaiHD.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "...", "Thử việc", "Chính thức", "Thời vụ" }));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Quản Lý Hợp Đồng Lao Động");

        tblHopDong.setFont(new java.awt.Font("Segoe UI", 2, 14)); // NOI18N
        tblHopDong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mã hợp đồng	", "Mã Nhân Sự ", "Loại hợp đồng	", "Ngày bắt đầu	", "Ngày kết thúc	"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHopDong.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tblHopDongAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        tblHopDong.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHopDongMouseClicked(evt);
            }
        });
        jScrollPane5.setViewportView(tblHopDong);

        btnTailai.setText("Tải Lại ");
        btnTailai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTailaiActionPerformed(evt);
            }
        });

        jLabel26.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel26.setText("Ngày bắt đầu\t");

        jLabel55.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel55.setText("Ngày kết thúc\t");

        btnXoaHD.setText("Xóa");
        btnXoaHD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaHDActionPerformed(evt);
            }
        });

        btnTimKiem.setText("Tìm kiếm");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(layout.createSequentialGroup()
                            .addContainerGap()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 1250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(layout.createSequentialGroup()
                                    .addGap(543, 543, 543)
                                    .addComponent(btnTailai))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(btnThemHD)
                                    .addGap(206, 206, 206)
                                    .addComponent(btnSuaHD)
                                    .addGap(761, 761, 761)
                                    .addComponent(btnXoaHD)
                                    .addGap(18, 18, 18)
                                    .addComponent(btnTimKiem))))
                        .addGroup(layout.createSequentialGroup()
                            .addGap(25, 25, 25)
                            .addComponent(jLabel24)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtMaNhanSuHD, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel25)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(cbxLoaiHD, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(53, 53, 53)
                            .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(DateNgayBD, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(65, 65, 65)
                            .addComponent(jLabel55)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(DateNgayKT, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(458, 458, 458)
                        .addComponent(jLabel1)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel55)
                            .addComponent(DateNgayKT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnThemHD)
                            .addComponent(btnXoaHD)
                            .addComponent(btnSuaHD)
                            .addComponent(btnTimKiem)
                            .addComponent(btnTailai))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 674, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel26)
                        .addComponent(jLabel25)
                        .addComponent(cbxLoaiHD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel24)
                        .addComponent(txtMaNhanSuHD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(DateNgayBD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtMaNhanSuHDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaNhanSuHDActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaNhanSuHDActionPerformed

    private void btnThemHDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemHDActionPerformed
        addHopDong();
    }//GEN-LAST:event_btnThemHDActionPerformed

    private void btnSuaHDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaHDActionPerformed
        updateHopDong();
    }//GEN-LAST:event_btnSuaHDActionPerformed

    private void tblHopDongAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblHopDongAncestorAdded
        fillTableHopDongLaoDong();
    }//GEN-LAST:event_tblHopDongAncestorAdded

    private void tblHopDongMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHopDongMouseClicked
        int index = tblHopDong.getSelectedRow();
        fillToTableHopDongLaoDong(index);
    }//GEN-LAST:event_tblHopDongMouseClicked

    private void btnTailaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTailaiActionPerformed
        reloadHopDong();
    }//GEN-LAST:event_btnTailaiActionPerformed

    private void btnXoaHDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaHDActionPerformed
        deleteHopDong();
    }//GEN-LAST:event_btnXoaHDActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        searchHopDong();
    }//GEN-LAST:event_btnTimKiemActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser DateNgayBD;
    private com.toedter.calendar.JDateChooser DateNgayKT;
    private javax.swing.JButton btnSuaHD;
    private javax.swing.JButton btnTailai;
    private javax.swing.JButton btnThemHD;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoaHD;
    private javax.swing.JComboBox<String> cbxLoaiHD;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel55;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTable tblHopDong;
    private javax.swing.JTextField txtMaNhanSuHD;
    // End of variables declaration//GEN-END:variables
}
