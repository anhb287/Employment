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


    public class Daotao_Form extends javax.swing.JInternalFrame {

    public Daotao_Form() {
        initComponents();
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        BasicInternalFrameUI ui = (BasicInternalFrameUI) this.getUI();
        ui.setNorthPane(null);
        fillTableDaoTao();
        txtMaNhanSuDT.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    searchDaoTao();
                    if (tblDaoTao.getRowCount() == 1) {
                        tblDaoTao.setRowSelectionInterval(0, 0);
                    }
                }
            }
        });
    }
          
   private void fillTableDaoTao() {
    DefaultTableModel model = (DefaultTableModel) tblDaoTao.getModel();
    model.setRowCount(0); // Xóa dữ liệu cũ

    String sql = "SELECT MaDaoTao, TenKhoaHoc, MaNhanSu, NgayBatDau, NgayKetThuc FROM daotao";

    try {
        Connection conn = JdbcHelper.getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rs = pstm.executeQuery();

        while (rs.next()) {
            Object[] rowData = {
                rs.getInt("MaDaoTao"), // Thêm cột này để dùng khi cập nhật
                rs.getString("TenKhoaHoc"),
                rs.getString("MaNhanSu"),
                rs.getDate("NgayBatDau"),
                rs.getDate("NgayKetThuc")
            };
            model.addRow(rowData);
        }

        rs.close();
        pstm.close();
        conn.close();

        // Ẩn cột MaDaoTao nếu không muốn người dùng thấy
        tblDaoTao.getColumnModel().getColumn(0).setMinWidth(0);
        tblDaoTao.getColumnModel().getColumn(0).setMaxWidth(0);
        tblDaoTao.getColumnModel().getColumn(0).setWidth(0);

        if (tblDaoTao.getRowCount() > 0) {
            tblDaoTao.setRowSelectionInterval(0, 0);
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(null, "Lỗi khi tải dữ liệu đào tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

  public void FillToTableDaoTao(int index) {
    if (index != -1) {
        // Gán mã đào tạo (ẩn ở cột 0)
        selectedMaDaoTao = Integer.parseInt(tblDaoTao.getValueAt(index, 0).toString()); // Cột 0: MaDaoTao

        // Các dữ liệu còn lại theo đúng thứ tự cột
        txtKhoaHoc.setText(tblDaoTao.getValueAt(index, 1).toString());       // Cột 1: Tên khóa học
        txtMaNhanSuDT.setText(tblDaoTao.getValueAt(index, 2).toString());    // Cột 2: Mã nhân sự

        try {
            // Cột 3: Ngày bắt đầu | Cột 4: Ngày kết thúc
            Date ngayBatDau = (Date) tblDaoTao.getValueAt(index, 3);
            Date ngayKetThuc = (Date) tblDaoTao.getValueAt(index, 4);

            DateNgayBD.setDate(ngayBatDau);
            DateNgayKT.setDate(ngayKetThuc);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi chuyển đổi ngày đào tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}




    void addDaoTao() {
    try {
        // Lấy và kiểm tra dữ liệu đầu vào
        String maNhanSu = txtMaNhanSuDT.getText().trim();
        String tenKhoaHoc = txtKhoaHoc.getText().trim();
        java.util.Date ngayBD = DateNgayBD.getDate();
        java.util.Date ngayKT = DateNgayKT.getDate();

        if (maNhanSu.isEmpty() || tenKhoaHoc.isEmpty() || ngayBD == null || ngayKT == null) {
            JOptionPane.showMessageDialog(null,
                    "Vui lòng điền đầy đủ thông tin.",
                    "Thiếu thông tin",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (ngayBD.after(ngayKT)) {
            JOptionPane.showMessageDialog(null,
                    "Ngày bắt đầu phải trước ngày kết thúc.",
                    "Lỗi ngày tháng",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = JdbcHelper.getConnection()) {

            // Kiểm tra mã nhân sự có tồn tại
            String sqlCheckNS = "SELECT COUNT(*) FROM nhansu WHERE MaNhanSu = ?";
            try (PreparedStatement checkNS = conn.prepareStatement(sqlCheckNS)) {
                checkNS.setString(1, maNhanSu);
                try (ResultSet rs = checkNS.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) == 0) {
                        JOptionPane.showMessageDialog(null,
                                "Mã nhân sự không tồn tại.",
                                "Lỗi dữ liệu",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            }

            // Kiểm tra trùng khóa học
            String checkSql = "SELECT COUNT(*) FROM daotao WHERE MaNhanSu = ? AND TenKhoaHoc = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, maNhanSu);
                checkStmt.setString(2, tenKhoaHoc);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(null,
                                "Đã đăng ký khóa học này.",
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                }
            }

            // Thêm dữ liệu mới
            String sql = "INSERT INTO daotao (TenKhoaHoc, MaNhanSu, NgayBatDau, NgayKetThuc) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setString(1, tenKhoaHoc);
                pstm.setString(2, maNhanSu);
                pstm.setDate(3, new java.sql.Date(ngayBD.getTime()));
                pstm.setDate(4, new java.sql.Date(ngayKT.getTime()));

                if (pstm.executeUpdate() > 0) {
                    fillTableDaoTao();
                    JOptionPane.showMessageDialog(null,
                            "Thêm khóa học thành công.",
                            "Thành công",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Reset form
                    txtMaNhanSuDT.setText("");
                    txtKhoaHoc.setText("");
                    DateNgayBD.setDate(null);
                    DateNgayKT.setDate(null);
                } else {
                    JOptionPane.showMessageDialog(null,
                            "Không thể thêm khóa học.",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null,
                "Lỗi dữ liệu. Vui lòng kiểm tra lại.",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null,
                "Có lỗi xảy ra. Vui lòng thử lại.",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }
}


    private int selectedMaDaoTao = -1; // Khai báo ngoài hàm để lưu lại mã đang chọn
    private void updateDaoTao() {
    try {
        if (selectedMaDaoTao == -1) {
            JOptionPane.showMessageDialog(null, "Không có bản ghi nào được chọn để cập nhật!");
            return;
        }

        Connection conn = JdbcHelper.getConnection();
        String sql = "UPDATE daotao SET TenKhoaHoc = ?, MaNhanSu = ?, NgayBatDau = ?, NgayKetThuc = ? WHERE MaDaoTao = ?";
        PreparedStatement pstm = conn.prepareStatement(sql);

        pstm.setString(1, txtKhoaHoc.getText().trim());
        pstm.setString(2, txtMaNhanSuDT.getText().trim()); // ✅ Sửa thành setString
        pstm.setDate(3, new java.sql.Date(DateNgayBD.getDate().getTime()));
        pstm.setDate(4, new java.sql.Date(DateNgayKT.getDate().getTime()));
        pstm.setInt(5, selectedMaDaoTao);

        int result = pstm.executeUpdate();
        if (result > 0) {
            fillTableDaoTao();
            JOptionPane.showMessageDialog(null, "Cập nhật thành công!");
            
        } else {
            JOptionPane.showMessageDialog(null, "Không tìm thấy mã đào tạo để cập nhật!");
        }

        pstm.close();
        conn.close();
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Lỗi khi cập nhật dữ liệu!");
    } catch (NullPointerException e) {
        JOptionPane.showMessageDialog(null, "Vui lòng nhập đầy đủ thông tin ngày bắt đầu và ngày kết thúc!");
    }
}


    
    private void deleteDaoTao() {
    int selectedRow = tblDaoTao.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(null, "Vui lòng chọn một dòng trong bảng để xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
        null,
        "Bạn có chắc chắn muốn xóa không?",
        "Xác nhận xóa",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        try {
            int maDaoTao = (int) tblDaoTao.getValueAt(selectedRow, 0); // Cột 0 là MaDaoTao

            try (Connection conn = JdbcHelper.getConnection();
                 PreparedStatement pstm = conn.prepareStatement("DELETE FROM daotao WHERE MaDaoTao = ?")) {

                pstm.setInt(1, maDaoTao);

                int rowsAffected = pstm.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(null, "Xóa thành công!");
                    fillTableDaoTao();

                    // Xóa trắng các ô nhập liệu
                    txtKhoaHoc.setText("");
                    txtMaNhanSuDT.setText("");
                    DateNgayBD.setDate(null);
                    DateNgayKT.setDate(null);
                } else {
                    JOptionPane.showMessageDialog(null, "Không tìm thấy dữ liệu để xóa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi xóa dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    } else {
        JOptionPane.showMessageDialog(null, "Hủy thao tác xóa!");
    }
}

private void searchDaoTao() {
    try {
        Connection conn = JdbcHelper.getConnection();
        String keyword = txtMaNhanSuDT.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập Mã Nhân Sự để tìm kiếm!");
            return;
        }
        String sql = "SELECT * FROM daotao WHERE MaNhanSu = ?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, keyword); // ✅ Truyền trực tiếp String, không cần parseInt nữa
        ResultSet rs = pstm.executeQuery();
        DefaultTableModel model = (DefaultTableModel) tblDaoTao.getModel();
        model.setRowCount(0);
        boolean hasData = false;
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("MaDaoTao"),
                rs.getString("TenKhoaHoc"),
                rs.getString("MaNhanSu"), // Nếu MaNhanSu là String
                rs.getDate("NgayBatDau"),
                rs.getDate("NgayKetThuc")
            });
            hasData = true;
        }
        if (!hasData) {
            JOptionPane.showMessageDialog(null, "Không tìm thấy dữ liệu! Hiển thị lại toàn bộ danh sách.");
            reloadDaoTao();
        } else {
            JOptionPane.showMessageDialog(null, "Đã tìm thấy nhân sự!");
            if (model.getRowCount() == 1) {
                tblDaoTao.setRowSelectionInterval(0, 0);
            }
        }
        rs.close();
        pstm.close();
        conn.close();
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Lỗi khi tìm kiếm!");
        reloadDaoTao();
    }
}

private void confirmReloadDaoTao() {
    int confirm = JOptionPane.showConfirmDialog(
        null,
        "Bạn có muốn load lại dữ liệu không?",
        "Xác nhận",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        reloadDaoTao();
    }
}

private void reloadDaoTao() {
    try (Connection conn = JdbcHelper.getConnection();
         PreparedStatement pstm = conn.prepareStatement("SELECT * FROM daotao");
         ResultSet rs = pstm.executeQuery()) {

        DefaultTableModel model = (DefaultTableModel) tblDaoTao.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("MaDaoTao"),
                rs.getString("TenKhoaHoc"),
                rs.getInt("MaNhanSu"),
                rs.getDate("NgayBatDau"),
                rs.getDate("NgayKetThuc")
            });
        }

        // Xóa trắng các ô nhập liệu
        txtMaNhanSuDT.setText("");
        txtKhoaHoc.setText("");
        DateNgayBD.setDate(null);
        DateNgayKT.setDate(null);

        JOptionPane.showMessageDialog(null, "Bạn đã làm mới dữ liệu thành công!");

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Lỗi khi tải lại dữ liệu!");
    }
}

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel6 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        DateNgayBD = new com.toedter.calendar.JDateChooser();
        DateNgayKT = new com.toedter.calendar.JDateChooser();
        jLabel4 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtKhoaHoc = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtMaNhanSuDT = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnTaiLaiDT = new javax.swing.JButton();
        btnTimKiem = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDaoTao = new javax.swing.JTable();

        setBackground(new java.awt.Color(255, 255, 255));
        setMinimumSize(new java.awt.Dimension(1978, 870));
        setPreferredSize(new java.awt.Dimension(1978, 870));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel6.setText("Quản lý Đào Tạo");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 0, -1, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Ngày Bắt Đầu");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 80, -1, -1));
        getContentPane().add(DateNgayBD, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 80, 146, -1));
        getContentPane().add(DateNgayKT, new org.netbeans.lib.awtextra.AbsoluteConstraints(960, 80, 146, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Ngày Kết Thúc");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 80, -1, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Tên khóa học");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, 100, 24));
        getContentPane().add(txtKhoaHoc, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 80, 169, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Mã Nhân viên");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 80, 100, -1));

        txtMaNhanSuDT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaNhanSuDTActionPerformed(evt);
            }
        });
        getContentPane().add(txtMaNhanSuDT, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 80, 169, -1));

        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });
        getContentPane().add(btnThem, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, -1, -1));

        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });
        getContentPane().add(btnSua, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 110, -1, -1));

        btnTaiLaiDT.setText("Tải Lại");
        btnTaiLaiDT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiDTActionPerformed(evt);
            }
        });
        getContentPane().add(btnTaiLaiDT, new org.netbeans.lib.awtextra.AbsoluteConstraints(960, 110, -1, -1));

        btnTimKiem.setText("Tìm kiếm");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });
        getContentPane().add(btnTimKiem, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 120, -1, -1));

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });
        getContentPane().add(btnXoa, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 120, -1, -1));

        tblDaoTao.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mã Đào Tạo", "Tên khóa học", "Mã Nhân viên", "Ngày bắt đầu", "Ngày kết thúc"
            }
        ));
        tblDaoTao.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tblDaoTaoAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        tblDaoTao.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDaoTaoMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblDaoTao);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 178, 1230, 640));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtMaNhanSuDTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaNhanSuDTActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaNhanSuDTActionPerformed

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        addDaoTao();
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        updateDaoTao();
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnTaiLaiDTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiDTActionPerformed
        confirmReloadDaoTao();
    }//GEN-LAST:event_btnTaiLaiDTActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        searchDaoTao();
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        deleteDaoTao();
    }//GEN-LAST:event_btnXoaActionPerformed

    private void tblDaoTaoAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblDaoTaoAncestorAdded
        fillTableDaoTao();
    }//GEN-LAST:event_tblDaoTaoAncestorAdded

    private void tblDaoTaoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDaoTaoMouseClicked

        int index = tblDaoTao.getSelectedRow();
        FillToTableDaoTao(index);
    }//GEN-LAST:event_tblDaoTaoMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser DateNgayBD;
    private com.toedter.calendar.JDateChooser DateNgayKT;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnTaiLaiDT;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblDaoTao;
    private javax.swing.JTextField txtKhoaHoc;
    private javax.swing.JTextField txtMaNhanSuDT;
    // End of variables declaration//GEN-END:variables
}
