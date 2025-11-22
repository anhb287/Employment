    package View;

import DAO.BaoHiemDAO;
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
import Model.QuanLyBaoHiem;
import java.util.List;


    public class Baohiem_form extends javax.swing.JInternalFrame {

    public Baohiem_form() {
        initComponents();
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        BasicInternalFrameUI ui = (BasicInternalFrameUI) this.getUI();
        ui.setNorthPane(null);
        fillTableBaoHiem();
        loadBaoHiem();
    }
         private void fillTableBaoHiem() {
        DefaultTableModel model = (DefaultTableModel) tblBaoHiem.getModel();
        model.setRowCount(0); // Xóa dữ liệu cũ

        String sql = "SELECT TenNhanSu, LoaiBaoHiem, NgayCap, NgayHetHan FROM baohiem";

        try {
            Connection conn = JdbcHelper.getConnection();
            PreparedStatement pstm = conn.prepareStatement(sql);
            ResultSet rs = pstm.executeQuery();

            while (rs.next()) {
                Object[] rowData = {
                    rs.getString("TenNhanSu"),
                    rs.getString("LoaiBaoHiem"),
                    rs.getDate("NgayCap"),
                    rs.getDate("NgayHetHan")
                };
                model.addRow(rowData);
            }

            rs.close();
            pstm.close();
            conn.close();

            // Chọn dòng đầu tiên nếu có dữ liệu
            if (tblBaoHiem.getRowCount() > 0) {
                tblBaoHiem.setRowSelectionInterval(0, 0);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi tải dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
  public void FillToTableBaoHiem(int index) {
    if (index != -1) { // Kiểm tra xem có dòng nào được chọn không
        txtTennhansu.setText(tblBaoHiem.getValueAt(index, 0).toString());
        txtLoaiBH.setText(tblBaoHiem.getValueAt(index, 1).toString());

        // Chuyển đổi chuỗi ngày thành java.util.Date để hiển thị trên JDateChooser
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // Định dạng của dữ liệu trong bảng
            Date ngayCap = sdf.parse(tblBaoHiem.getValueAt(index, 2).toString());
            Date ngayHetHan = sdf.parse(tblBaoHiem.getValueAt(index, 3).toString());
            DateNgayCap.setDate(ngayCap);
            DateNgayHetHan.setDate(ngayHetHan);
        } catch (ParseException | java.text.ParseException ex) {
            Logger.getLogger(QuanLyBaoHiem.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(null, "Lỗi chuyển đổi ngày!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
        private void loadBaoHiem() {
        try {
            Connection conn = JdbcHelper.getConnection(); // Lấy Connection
            BaoHiemDAO baoHiemDAO = new BaoHiemDAO(conn); // Truyền Connection vào DAO

            List<QuanLyBaoHiem> list = baoHiemDAO.getAll(); // Lấy danh sách bảo hiểm
            DefaultTableModel model = (DefaultTableModel) tblBaoHiem.getModel();
            model.setRowCount(0);

            for (QuanLyBaoHiem bh : list) {
                model.addRow(new Object[]{
                    bh.getMaBaoHiem(), bh.getTenNhanSu(), bh.getLoaiBaoHiem(), bh.getNgayCap(), bh.getNgayHetHan()
                });
            }
        } catch (SQLException e) {
            e.printStackTrace(); // In lỗi ra console (hoặc hiển thị thông báo)
            JOptionPane.showMessageDialog(null, "Lỗi khi tải dữ liệu bảo hiểm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }    
  
  
private void themBaoHiem() {
    try {
        String tenNhanSu = txtTennhansu.getText().trim();
        String loaiBH = txtLoaiBH.getText().trim();
        Date ngayCap = DateNgayCap.getDate();
        Date ngayHetHan = DateNgayHetHan.getDate();

        if (tenNhanSu.isEmpty() || loaiBH.isEmpty() || ngayCap == null || ngayHetHan == null) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        if (ngayCap.after(ngayHetHan)) {
            JOptionPane.showMessageDialog(null, "Ngày cấp không được sau ngày hết hạn!");
            return;
        }

        QuanLyBaoHiem bh = new QuanLyBaoHiem(tenNhanSu, loaiBH, ngayCap, ngayHetHan);
        BaoHiemDAO bhDao = new BaoHiemDAO(JdbcHelper.getConnection());
        bhDao.insert(bh);

        fillTableBaoHiem(); 
        JOptionPane.showMessageDialog(null, "Thêm bảo hiểm thành công!");

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(null, "Lỗi thêm bảo hiểm: " + ex.getMessage());
        ex.printStackTrace();
    }
}

  
  private void suaBaoHiem() {
    try {
        int selectedRow = tblBaoHiem.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, "Vui lòng chọn bảo hiểm cần sửa.");
            return;
        }

        String tenNhanSu = txtTennhansu.getText().trim();
        String loaiBaoHiem = txtLoaiBH.getText().trim();
        Date ngayCap = DateNgayCap.getDate();
        Date ngayHetHan = DateNgayHetHan.getDate();

        if (tenNhanSu.isEmpty() || loaiBaoHiem.isEmpty() || ngayCap == null || ngayHetHan == null) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        QuanLyBaoHiem bh = new QuanLyBaoHiem( tenNhanSu, loaiBaoHiem, ngayCap, ngayHetHan);
        BaoHiemDAO baoHiemDAO = new BaoHiemDAO(JdbcHelper.getConnection());

        if (baoHiemDAO.updateTheoTenNhanSu(bh)) {
            JOptionPane.showMessageDialog(null, "Cập nhật bảo hiểm thành công!");
            fillTableBaoHiem();
        } else {
            JOptionPane.showMessageDialog(null, "Không tìm thấy bảo hiểm để cập nhật!");
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Lỗi khi cập nhật: " + e.getMessage());
        e.printStackTrace();
    }
}


    private void xoaBaoHiem() {
    try {
        int selectedRow = tblBaoHiem.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, "Vui lòng chọn bản ghi cần xóa!");
            return;
        }

        int maBaoHiem = Integer.parseInt(tblBaoHiem.getValueAt(selectedRow, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(null, 
                        "Bạn có chắc chắn muốn xóa bảo hiểm mã: " + maBaoHiem + "?", 
                        "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            BaoHiemDAO bhDao = new BaoHiemDAO(JdbcHelper.getConnection());
            bhDao.delete(maBaoHiem);
            fillTableBaoHiem();
            JOptionPane.showMessageDialog(null, "Xóa thành công!");
        }

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(null, "Lỗi khi xóa: " + ex.getMessage());
        ex.printStackTrace();
    }
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtLoaiBH = new javax.swing.JTextField();
        btnTimKiem = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        DateNgayHetHan = new com.toedter.calendar.JDateChooser();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblBaoHiem = new javax.swing.JTable();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        txtTennhansu = new javax.swing.JTextField();
        DateNgayCap = new com.toedter.calendar.JDateChooser();

        setBackground(new java.awt.Color(255, 255, 255));
        setMinimumSize(new java.awt.Dimension(1978, 870));
        setPreferredSize(new java.awt.Dimension(1978, 870));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().add(txtLoaiBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 90, 230, -1));

        btnTimKiem.setText("Tìm kiếm");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });
        getContentPane().add(btnTimKiem, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 130, -1, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Tên Nhân viên");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, -1, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Ngày cấp");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 90, -1, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Loại bảo hiểm");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 90, -1, -1));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Ngày hết hạn");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(990, 90, -1, -1));
        getContentPane().add(DateNgayHetHan, new org.netbeans.lib.awtextra.AbsoluteConstraints(1090, 90, 150, -1));

        tblBaoHiem.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Tên nhân viên ", "Loại bảo hiểm", " Ngày cấp", "Ngày hết hạn "
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblBaoHiem.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tblBaoHiemAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        tblBaoHiem.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblBaoHiemMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblBaoHiem);

        getContentPane().add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 185, 1249, 640));

        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });
        getContentPane().add(btnThem, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 130, -1, -1));

        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });
        getContentPane().add(btnSua, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 130, -1, -1));

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });
        getContentPane().add(btnXoa, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 130, -1, -1));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Quản lý Bảo Hiểm");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 0, -1, -1));
        getContentPane().add(txtTennhansu, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 90, 230, -1));
        getContentPane().add(DateNgayCap, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 90, 150, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblBaoHiemAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblBaoHiemAncestorAdded
        fillTableBaoHiem();
    }//GEN-LAST:event_tblBaoHiemAncestorAdded

    private void tblBaoHiemMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblBaoHiemMouseClicked
        int index = tblBaoHiem.getSelectedRow(); // Lấy chỉ số dòng được chọn
        FillToTableBaoHiem(index); // Hiển thị dữ liệu lên các ô nhập liệu
    }//GEN-LAST:event_tblBaoHiemMouseClicked

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        themBaoHiem();
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        suaBaoHiem();
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        xoaBaoHiem();
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        String keyword = txtLoaiBH.getText().trim();

    if (keyword.isEmpty()) {
        JOptionPane.showMessageDialog(null, "Vui lòng nhập tên nhân sự cần tìm!");
        return;
    }

    try {
        BaoHiemDAO bhDao = new BaoHiemDAO(JdbcHelper.getConnection()); // Thêm dòng này
        List<QuanLyBaoHiem> list = bhDao.findByTenNhanSu(keyword);
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Không tìm thấy kết quả phù hợp!");
        } else {
            fillTableBaoHiem();
            JOptionPane.showMessageDialog(null, "Tìm thấy " + list.size() + " kết quả.");
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(null, "Lỗi tìm kiếm: " + ex.getMessage());
    }
    }//GEN-LAST:event_btnTimKiemActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser DateNgayCap;
    private com.toedter.calendar.JDateChooser DateNgayHetHan;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblBaoHiem;
    private javax.swing.JTextField txtLoaiBH;
    private javax.swing.JTextField txtTennhansu;
    // End of variables declaration//GEN-END:variables
}
