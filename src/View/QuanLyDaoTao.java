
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
import javax.swing.table.DefaultTableModel;


public class QuanLyDaoTao extends javax.swing.JFrame {

    /**
     * Creates new form DaoTaoPhatTrien
     */
    public QuanLyDaoTao() {
        initComponents();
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
                rs.getInt("MaDaoTao"),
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

        // Chọn dòng đầu tiên nếu có dữ liệu
        if (tblDaoTao.getRowCount() > 0) {
            tblDaoTao.setRowSelectionInterval(0, 0);
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu đào tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

public void FillToTableDaoTao(int index) {
    if (index != -1) { // Kiểm tra xem có dòng nào được chọn không
        txtMaDT.setText(tblDaoTao.getValueAt(index, 0).toString());
        txtKhoaHoc.setText(tblDaoTao.getValueAt(index, 1).toString());

        // Cập nhật JTextField Nhân viên theo mã
        String maNhanVien = tblDaoTao.getValueAt(index, 2).toString();
        txtMaNhanSuDT.setText(maNhanVien); // Gán trực tiếp mã nhân viên vào JTextField

        // Chuyển đổi ngày từ bảng sang JDateChooser
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // Định dạng ngày trong bảng
            Date ngayBatDau = sdf.parse(tblDaoTao.getValueAt(index, 3).toString());
            Date ngayKetThuc = sdf.parse(tblDaoTao.getValueAt(index, 4).toString());

            DateNgayBD.setDate(ngayBatDau);
            DateNgayKT.setDate(ngayKetThuc);
        } catch (ParseException | java.text.ParseException ex) {
            Logger.getLogger(QuanLyDaoTao.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Lỗi chuyển đổi ngày đào tạo!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
    public void callAddDaoTao() {
    addDaoTao();
}

    
    void addDaoTao() {
    try {
        Connection conn = JdbcHelper.getConnection();
        
        String maNhanSuText = txtMaNhanSuDT.getText().trim();
        if (maNhanSuText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập dữ liệu !", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int maNhanSu = Integer.parseInt(maNhanSuText);
        
        // Kiểm tra xem nhân sự đã đăng ký khóa học này chưa
        String checkSql = "SELECT COUNT(*) FROM daotao WHERE MaNhanSu = ? AND TenKhoaHoc = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setInt(1, maNhanSu);
        checkStmt.setString(2, txtKhoaHoc.getText().trim());
        ResultSet rs = checkStmt.executeQuery();
        rs.next();
        int count = rs.getInt(1);

        if (count > 0) {
            JOptionPane.showMessageDialog(this, "Nhân sự này đã đăng ký khóa học này!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        } 

        // Thêm dữ liệu vào bảng daotao
        String sql = "INSERT INTO daotao (TenKhoaHoc, MaNhanSu, NgayBatDau, NgayKetThuc) VALUES (?, ?, ?, ?)";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, txtKhoaHoc.getText().trim());
        pstm.setInt(2, maNhanSu);
        pstm.setDate(3, new java.sql.Date(DateNgayBD.getDate().getTime()));
        pstm.setDate(4, new java.sql.Date(DateNgayKT.getDate().getTime()));

        pstm.executeUpdate();
        fillTableDaoTao();
        JOptionPane.showMessageDialog(this, "Thêm khóa học thành công!");
       
        // Đóng kết nối
        pstm.close();
        rs.close();
        checkStmt.close();
        conn.close();
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi thêm khóa học!");
    }
}

    private void updateDaoTao() {
        try {
            Connection conn = JdbcHelper.getConnection();
            String sql = "UPDATE daotao SET TenKhoaHoc=?, MaNhanSu=?, NgayBatDau=?, NgayKetThuc=? WHERE MaDaoTao=?";
            PreparedStatement pstm = conn.prepareStatement(sql);
            
            pstm.setString(1, txtKhoaHoc.getText());
            pstm.setInt(2, Integer.parseInt(txtMaNhanSuDT.getText().trim()));
            pstm.setDate(3, new java.sql.Date(DateNgayBD.getDate().getTime()));
            pstm.setDate(4, new java.sql.Date(DateNgayKT.getDate().getTime()));
            pstm.setInt(5, Integer.parseInt(txtMaDT.getText()));
            
            pstm.executeUpdate();
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            fillTableDaoTao();
            pstm.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật dữ liệu!");
        }
    }
private void deleteDaoTao() {
    try {
        int confirm = JOptionPane.showConfirmDialog(
            this, 
            "Bạn có chắc chắn muốn xóa không?", 
            "Xác nhận xóa", 
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            Connection conn = JdbcHelper.getConnection();
            String sql = "DELETE FROM daotao WHERE MaDaoTao=?";
            PreparedStatement pstm = conn.prepareStatement(sql);

            pstm.setInt(1, Integer.parseInt(txtMaDT.getText()));

            int rowsAffected = pstm.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                fillTableDaoTao();
                
                // Xóa trắng các ô nhập liệu sau khi xóa thành công
                txtMaDT.setText("");
                txtKhoaHoc.setText("");
                txtMaNhanSuDT.setText("");
                DateNgayBD.setDate(null);
                DateNgayKT.setDate(null);
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy dữ liệu để xóa!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

            pstm.close();
            conn.close();
        } else {
            JOptionPane.showMessageDialog(this, "Hủy thao tác xóa!");
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi xóa dữ liệu!");
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập mã đào tạo hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
    private void searchDaoTao() {
        try {
            Connection conn = JdbcHelper.getConnection();
            String keyword = txtMaNhanSuDT.getText().trim();
            if (keyword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã Nhân Sự để tìm kiếm!");
                return;
            }
            String sql = "SELECT * FROM daotao WHERE MaNhanSu = ?";
            PreparedStatement pstm = conn.prepareStatement(sql);
            pstm.setInt(1, Integer.parseInt(keyword));
            ResultSet rs = pstm.executeQuery();
            DefaultTableModel model = (DefaultTableModel) tblDaoTao.getModel();
            model.setRowCount(0);
            boolean hasData = false;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("MaDaoTao"),
                    rs.getString("TenKhoaHoc"),
                    rs.getInt("MaNhanSu"),
                    rs.getDate("NgayBatDau"),
                    rs.getDate("NgayKetThuc")
                });
                hasData = true;
            }
            if (!hasData) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy dữ liệu! Hiển thị lại toàn bộ danh sách.");
                reloadDaoTao();
            } else {
                JOptionPane.showMessageDialog(this, "Đã tìm thấy nhân sự!");
                if (model.getRowCount() == 1) {
                    tblDaoTao.setRowSelectionInterval(0, 0);
                }
            }
            rs.close();
            pstm.close();
            conn.close();
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm! Vui lòng nhập số nguyên hợp lệ.");
            reloadDaoTao();
        }
    }
    private void confirmReloadDaoTao() {
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có muốn load lại dữ liệu không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            reloadDaoTao();
            JOptionPane.showMessageDialog(this, "Bạn đã làm mới dữ liệu thành công!");
        }
    }

private void reloadDaoTao() {
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có muốn làm mới lại dữ liệu không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = JdbcHelper.getConnection();
                String sql = "SELECT * FROM daotao";
                PreparedStatement pstm = conn.prepareStatement(sql);
                ResultSet rs = pstm.executeQuery();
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
                txtMaDT.setText("");
                txtKhoaHoc.setText("");
                DateNgayBD.setDate(null);
                DateNgayKT.setDate(null);
                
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

        jLabel1 = new javax.swing.JLabel();
        txtMaDT = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtKhoaHoc = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDaoTao = new javax.swing.JTable();
        DateNgayBD = new com.toedter.calendar.JDateChooser();
        DateNgayKT = new com.toedter.calendar.JDateChooser();
        jLabel6 = new javax.swing.JLabel();
        txtMaNhanSuDT = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnTaiLaiDT = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnTimKiem = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Mã đào tạo");

        txtMaDT.setEditable(false);
        txtMaDT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaDTActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Tên khóa học");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Ngày Bắt Đầu");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Ngày Kết Thúc");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText(" Nhân viên");

        tblDaoTao.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mã đào tạo", "Tên khóa học", " Nhân viên", "Ngày bắt đầu", "Ngày kết thúc"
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

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel6.setText("Quản lý Đào Tạo");

        txtMaNhanSuDT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaNhanSuDTActionPerformed(evt);
            }
        });

        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });

        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });

        btnTaiLaiDT.setText("Tải Lại");
        btnTaiLaiDT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiDTActionPerformed(evt);
            }
        });

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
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
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnThem)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnXoa))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(207, 207, 207)
                                .addComponent(jLabel6)
                                .addGap(0, 64, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 123, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnSua)
                                        .addGap(49, 49, 49)
                                        .addComponent(btnTaiLaiDT))
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(txtMaNhanSuDT, javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtMaDT, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 169, Short.MAX_VALUE)
                                        .addComponent(txtKhoaHoc, javax.swing.GroupLayout.Alignment.LEADING)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(7, 7, 7))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(54, 54, 54)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(btnTimKiem)
                                            .addComponent(jLabel4))))
                                .addGap(5, 5, 5)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(DateNgayKT, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                            .addComponent(DateNgayBD, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGap(31, 31, 31))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel6)
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtMaDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(DateNgayBD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtKhoaHoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(DateNgayKT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(txtMaNhanSuDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jLabel3)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel4)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 17, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem)
                    .addComponent(btnSua)
                    .addComponent(btnXoa)
                    .addComponent(btnTimKiem)
                    .addComponent(btnTaiLaiDT))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 284, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtMaDTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaDTActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaDTActionPerformed

    private void tblDaoTaoAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblDaoTaoAncestorAdded
        fillTableDaoTao();
    }//GEN-LAST:event_tblDaoTaoAncestorAdded

    private void tblDaoTaoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDaoTaoMouseClicked
     int index = tblDaoTao.getSelectedRow();
        FillToTableDaoTao(index);
    }//GEN-LAST:event_tblDaoTaoMouseClicked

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
        reloadDaoTao();
    }//GEN-LAST:event_btnTaiLaiDTActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        deleteDaoTao();
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        searchDaoTao();
    }//GEN-LAST:event_btnTimKiemActionPerformed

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
            java.util.logging.Logger.getLogger(QuanLyDaoTao.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(QuanLyDaoTao.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(QuanLyDaoTao.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(QuanLyDaoTao.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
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
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new QuanLyDaoTao().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser DateNgayBD;
    private com.toedter.calendar.JDateChooser DateNgayKT;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnTaiLaiDT;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblDaoTao;
    private javax.swing.JTextField txtKhoaHoc;
    private javax.swing.JTextField txtMaDT;
    private javax.swing.JTextField txtMaNhanSuDT;
    // End of variables declaration//GEN-END:variables
}
