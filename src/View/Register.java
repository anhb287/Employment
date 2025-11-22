
package View;

        import com.formdev.flatlaf.FlatLightLaf;
        import javax.swing.ImageIcon;
        import javax.swing.UIManager;
        import JdbcHelper.JdbcHelper;
        import View.LoginForm.SecurityUtil;
        import com.formdev.flatlaf.FlatLightLaf;
        import java.awt.Color;
        import java.awt.Graphics2D;
        import java.awt.Image;
        import java.awt.geom.RoundRectangle2D;
        import java.awt.image.BufferedImage;
        import javax.swing.UIManager;
        import javax.crypto.SecretKey; 
        import java.sql.*;
        import java.util.Base64;
        import javax.crypto.spec.SecretKeySpec;
        import javax.swing.ImageIcon;
        import javax.swing.JOptionPane;
        import java.security.MessageDigest;
        import java.security.NoSuchAlgorithmException;
        import javax.swing.JFrame;

public class Register extends javax.swing.JFrame {
        private int PT1 = 0, PT2 = 0;
        private final ImageIcon open = changeIconColor(new ImageIcon(getClass().getResource("/Image/view.png")), Color.WHITE);
        private final ImageIcon Close = changeIconColor(new ImageIcon(getClass().getResource("/Image/hide-password.png")), Color.WHITE);
    
    
        private ImageIcon changeIconColor(ImageIcon icon, Color newColor) {
        Image image = icon.getImage();
        BufferedImage bufferedImage = new BufferedImage(
            image.getWidth(null),
            image.getHeight(null),
            BufferedImage.TYPE_INT_ARGB
    );

    Graphics2D g = bufferedImage.createGraphics();
    g.drawImage(image, 0, 0, null);

    for (int x = 0; x < bufferedImage.getWidth(); x++) {
        for (int y = 0; y < bufferedImage.getHeight(); y++) {
            int rgba = bufferedImage.getRGB(x, y);
            Color col = new Color(rgba, true);
            if (col.getAlpha() > 0) { // Chỉ đổi pixel có màu
                bufferedImage.setRGB(x, y, newColor.getRGB());
            }
        }
    }

    g.dispose();
    return new ImageIcon(bufferedImage);
}
    public Register() {
         // Xóa viền cửa sổ (kể cả nút X, phóng to, thu nhỏ)
        setUndecorated(true);
        initComponents();
        setTitle("Đăng Kí");
        setLocationRelativeTo(null);
        txtUsername.putClientProperty("JComponent.roundRect", true);
        txtUsername.putClientProperty("JComponent.arc", 10); // Bo góc 10px
        txtMail6.putClientProperty("JComponent.roundRect", true);
        txtMail6.putClientProperty("JComponent.arc", 10); // Bo góc 10px
        txtPass.putClientProperty("JComponent.roundRect", true);
        txtPass.putClientProperty("JComponent.arc", 10);
        txtConfirm.putClientProperty("JComponent.roundRect", true);
        txtConfirm.putClientProperty("JComponent.arc", 10);
        setWindowRoundedCorners(30); // Đặt góc bo tròn ở đây

    }
    
        private void setWindowRoundedCorners(int arc) {
        // Bo tròn góc cửa sổ
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));
    }
        private boolean isValidEmail(String email) {
    // Regex kiểm tra định dạng email
    String emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
    return email.matches(emailRegex);
}

    
    private void register() {
    String username = txtUsername.getText().trim();
     String email = txtMail6.getText().trim();
    String password = String.valueOf(txtPass.getPassword()).trim();
    String confirmPassword = String.valueOf(txtConfirm.getPassword()).trim();

    if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }
    if (!isValidEmail(email)) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đúng email để có thể đăng ký tài khoản!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }


    if (!password.equals(confirmPassword)) {
        JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    try (Connection conn = JdbcHelper.getConnection()) {
        String checkQuery = "SELECT * FROM taikhoan WHERE TenDangNhap = ?";
        PreparedStatement checkStm = conn.prepareStatement(checkQuery);
        checkStm.setString(1, username);
        ResultSet rs = checkStm.executeQuery();

        if (rs.next()) {
            JOptionPane.showMessageDialog(this, "Tài khoản đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Không mã hóa MD5 trong Java, để MySQL xử lý
        String insertQuery = "INSERT INTO taikhoan (TenDangNhap, MatKhau, VaiTro, Email) VALUES (?, ?, ?, ?)";
        PreparedStatement insertStm = conn.prepareStatement(insertQuery);
        insertStm.setString(1, username);
        insertStm.setString(2, password); // Lưu trực tiếp, trigger sẽ mã hóa
        insertStm.setString(3, "NhanVien");
        insertStm.setString(4, email);

        int rowsInserted = insertStm.executeUpdate();
        if (rowsInserted > 0) {
            JOptionPane.showMessageDialog(this, "Đăng ký thành công!");
            LoginForm lgf = new LoginForm();
            lgf.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Đăng ký thất bại, vui lòng thử lại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi kết nối cơ sở dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}





    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lbTieuDe = new javax.swing.JLabel();
        lbUserName = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lbXacnhanMK = new javax.swing.JLabel();
        lbpass = new javax.swing.JLabel();
        btnThoat = new javax.swing.JButton();
        txtPass = new javax.swing.JPasswordField();
        txtConfirm = new javax.swing.JPasswordField();
        btnRegister = new javax.swing.JButton();
        btnLogin = new javax.swing.JButton();
        lbconfirm = new javax.swing.JLabel();
        lbXempass = new javax.swing.JLabel();
        txtMail6 = new javax.swing.JTextField();
        mail = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(153, 153, 255));
        setMinimumSize(new java.awt.Dimension(748, 512));
        setUndecorated(true);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbTieuDe.setFont(new java.awt.Font("Segoe UI Semibold", 0, 28)); // NOI18N
        lbTieuDe.setForeground(new java.awt.Color(245, 245, 220));
        lbTieuDe.setText("Đăng Ký ");
        getContentPane().add(lbTieuDe, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 60, -1, -1));

        lbUserName.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        lbUserName.setForeground(new java.awt.Color(255, 255, 255));
        lbUserName.setText("Tên Đăng Nhập ");
        getContentPane().add(lbUserName, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 100, -1, -1));

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtUsername.setForeground(new java.awt.Color(102, 102, 102));
        getContentPane().add(txtUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 130, 290, 30));

        lbXacnhanMK.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        lbXacnhanMK.setForeground(new java.awt.Color(255, 255, 255));
        lbXacnhanMK.setText("Xác Nhận Mật Khẩu");
        getContentPane().add(lbXacnhanMK, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 280, -1, -1));

        lbpass.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        lbpass.setForeground(new java.awt.Color(255, 255, 255));
        lbpass.setText("Mật Khẩu");
        getContentPane().add(lbpass, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 220, -1, -1));

        btnThoat.setBackground(new java.awt.Color(255, 255, 255));
        btnThoat.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnThoat.setForeground(new java.awt.Color(0, 153, 153));
        btnThoat.setText("Thoát");
        btnThoat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThoatActionPerformed(evt);
            }
        });
        getContentPane().add(btnThoat, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 400, 310, 40));
        getContentPane().add(txtPass, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 250, 240, 30));
        getContentPane().add(txtConfirm, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 310, 240, 30));

        btnRegister.setBackground(new java.awt.Color(255, 255, 255));
        btnRegister.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnRegister.setForeground(new java.awt.Color(0, 153, 153));
        btnRegister.setText("Đăng Ký");
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });
        getContentPane().add(btnRegister, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 350, 140, 40));

        btnLogin.setBackground(new java.awt.Color(255, 255, 255));
        btnLogin.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnLogin.setForeground(new java.awt.Color(0, 153, 153));
        btnLogin.setText("Đăng Nhập");
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        getContentPane().add(btnLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 350, 140, 40));

        lbconfirm.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/hide-password.png"))); // NOI18N
        lbconfirm.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                lbconfirmAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        lbconfirm.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbconfirmMouseClicked(evt);
            }
        });
        getContentPane().add(lbconfirm, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 250, -1, 30));

        lbXempass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/hide-password.png"))); // NOI18N
        lbXempass.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                lbXempassAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        lbXempass.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbXempassMouseClicked(evt);
            }
        });
        getContentPane().add(lbXempass, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 310, -1, 30));

        txtMail6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMail6ActionPerformed(evt);
            }
        });
        getContentPane().add(txtMail6, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 190, 290, 30));

        mail.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        mail.setForeground(new java.awt.Color(255, 255, 255));
        mail.setText("Mail");
        getContentPane().add(mail, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 160, -1, -1));

        jLabel2.setBackground(new java.awt.Color(204, 204, 255));
        jLabel2.setForeground(new java.awt.Color(153, 204, 255));
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/Form_Login.png"))); // NOI18N
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnThoatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThoatActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btnThoatActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        LoginForm lgf = new LoginForm();
        lgf.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLoginActionPerformed

    private void lbconfirmAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_lbconfirmAncestorAdded
        // TODO add your handling code here:
    }//GEN-LAST:event_lbconfirmAncestorAdded

    private void lbconfirmMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbconfirmMouseClicked
        if (PT1 == 0) {
            txtPass.setEchoChar((char) 0); // Hiện mật khẩu
            PT1 = 1;
            lbconfirm.setIcon(open); // Đổi icon sang mở mắt (hoặc biểu tượng phù hợp)
        }
        else if (PT1 == 1) {
            txtPass.setEchoChar('*'); // Ẩn mật khẩu
            PT1 = 0;
            lbconfirm.setIcon(Close); // Đổi icon về đóng mắt
        }
    }//GEN-LAST:event_lbconfirmMouseClicked

    private void lbXempassAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_lbXempassAncestorAdded
        // TODO add your handling code here:
    }//GEN-LAST:event_lbXempassAncestorAdded

    private void lbXempassMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbXempassMouseClicked
            if (PT2 == 0) {
            txtConfirm.setEchoChar((char) 0); // Hiện mật khẩu
            PT2 = 1;
            lbXempass.setIcon(open); // Đổi icon sang mở mắt (hoặc biểu tượng phù hợp)
        }
        else if (PT2 == 1) {
            txtConfirm.setEchoChar('*'); // Ẩn mật khẩu
            PT2 = 0;
            lbXempass.setIcon(Close); // Đổi icon về đóng mắt
        }
    }//GEN-LAST:event_lbXempassMouseClicked

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        register();
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void txtMail6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMail6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMail6ActionPerformed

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
            java.util.logging.Logger.getLogger(Register.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Register.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Register.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Register.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Register().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnRegister;
    private javax.swing.JButton btnThoat;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel lbTieuDe;
    private javax.swing.JLabel lbUserName;
    private javax.swing.JLabel lbXacnhanMK;
    private javax.swing.JLabel lbXempass;
    private javax.swing.JLabel lbconfirm;
    private javax.swing.JLabel lbpass;
    private javax.swing.JLabel mail;
    private javax.swing.JPasswordField txtConfirm;
    private javax.swing.JTextField txtMail6;
    private javax.swing.JPasswordField txtPass;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
