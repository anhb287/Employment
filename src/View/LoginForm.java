
    package View;
    import JdbcHelper.JdbcHelper;
    import com.formdev.flatlaf.FlatLightLaf;
    import java.awt.Color;
    import java.awt.Graphics2D;
    import java.awt.Image;
    import java.awt.geom.RoundRectangle2D;
    import javax.swing.UIManager;
    import javax.crypto.SecretKey; 
    import java.sql.*;
    import java.util.Base64;
    import javax.crypto.spec.SecretKeySpec;
    import javax.swing.ImageIcon;
    import javax.swing.JOptionPane;
    import java.security.MessageDigest;
    import java.security.NoSuchAlgorithmException;
    import javax.swing.JDialog;
    import javax.swing.JLabel;
    import javax.swing.SwingUtilities;
    import javax.swing.SwingWorker;
    import java.util.List;
    import javax.swing.JFrame;
    import javax.swing.JRootPane;
    import java.awt.image.BufferedImage;


    public class LoginForm extends javax.swing.JFrame {
        //LC với PT là số int để cho ứng dụng biết mình ở form nào
    private int KTraNut = 0, PT = 0;
    private String currentUserRole; // Biến lưu vai trò của người dùng hiện tại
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

    public LoginForm() {
        // Xóa viền cửa sổ (kể cả nút X, phóng to, thu nhỏ)
        setUndecorated(true);
        initComponents();
        setTitle("Login");
        setLocationRelativeTo(null);
        txtUsername.putClientProperty("JComponent.roundRect", true);
        txtUsername.putClientProperty("JComponent.arc", 10); // Bo góc 10px
        txtPass.putClientProperty("JComponent.roundRect", true);
        txtPass.putClientProperty("JComponent.arc", 10);
        setWindowRoundedCorners(30); // Đặt góc bo tròn ở đây

    }
        private void setWindowRoundedCorners(int arc) {
        // Bo tròn góc cửa sổ
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));
    }
    
    public class SecurityUtil {
    public static String hashPasswordMD5(String password) {
        if (password == null || password.isEmpty()) {
            return ""; // Tránh lỗi mã hóa khi mật khẩu rỗng
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(password.getBytes());
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b)); // Chuyển byte sang hex
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Lỗi mã hóa MD5", e);
        }
    }
}
        private void login() {
            // Tạo hộp thoại loading
            JDialog loginProcessDialog = new JDialog(this, "Đang đăng nhập", true);
            JLabel processLabel = new JLabel("<html><center><b>Đang đăng nhập vào hệ thống...</b><br>Vui lòng chờ!</center></html>", JLabel.CENTER);
            loginProcessDialog.setSize(250, 120);
            loginProcessDialog.setLocationRelativeTo(this);
            loginProcessDialog.setUndecorated(true);
            loginProcessDialog.add(processLabel);
            // Hiển thị hộp thoại loading trước khi chạy tiến trình đăng nhập
            SwingUtilities.invokeLater(() -> loginProcessDialog.setVisible(true));
            // Dùng SwingWorker để xử lý nền
            SwingWorker<Boolean, String> worker = new SwingWorker<>() {
                private String role = "";
                @Override
                protected Boolean doInBackground() {
                    try {
                        // Giả lập độ trễ 500ms để tránh UI bị giật lag
                        Thread.sleep(500);

                        try (Connection conn = JdbcHelper.getConnection()) {
                            String query = "SELECT MatKhau, VaiTro FROM taikhoan WHERE TenDangNhap = ?";
                            PreparedStatement stm = conn.prepareStatement(query);
                            stm.setString(1, txtUsername.getText().trim());
                            ResultSet rs = stm.executeQuery();
                            if (rs.next()) {
                                String storedPassword = rs.getString("MatKhau");
                                role = rs.getString("VaiTro");
                                // Kiểm tra mật khẩu nhập vào
                                String enteredPassword = new String(txtPass.getPassword()).trim();
                                String enteredPasswordHash = SecurityUtil.hashPasswordMD5(enteredPassword);
                                return enteredPasswordHash.equalsIgnoreCase(storedPassword);
                            }
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                        publish("Lỗi kết nối cơ sở dữ liệu!");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return false;
                }
                @Override
                protected void process(List<String> chunks) {
                    // Hiển thị lỗi nếu có
                    for (String message : chunks) {
                        JOptionPane.showMessageDialog(null, message);
                    }
                }
                @Override
                protected void done() {
                    loginProcessDialog.dispose();

                    try {
                        if (get()) {
                            Main_Test.currentUserRole = role;
                             // Gán vai trò cho biến toàn cục
                            JOptionPane.showMessageDialog(null, "Đăng nhập thành công!\nVai trò: " + role);

                            // Mở giao diện chính với vai trò
                            Main_Test menu = new Main_Test();
                            menu.setTenDangNhap(txtUsername.getText().trim(), role);
                            menu.setVisible(true);
                            dispose();
                        } else {
                            JOptionPane.showMessageDialog(null, "Sai tài khoản hoặc mật khẩu!");
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null, "Lỗi khi xử lý đăng nhập!");
                        e.printStackTrace();
                    }
                }

            };

            worker.execute(); // Bắt đầu xử lý đăng nhập
        }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        btnLogin = new javax.swing.JButton();
        txtPass = new javax.swing.JPasswordField();
        btnThoat = new javax.swing.JButton();
        btnREGISTER = new javax.swing.JButton();
        lbXemPass = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();

        jLabel2.setText("jLabel2");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Segoe UI Semibold", 0, 28)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(245, 245, 220));
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/avatar.png"))); // NOI18N
        jLabel3.setText("Đăng Nhập");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 70, 190, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Tên đăng nhập");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 130, -1, -1));

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtUsername.setForeground(new java.awt.Color(102, 102, 102));
        getContentPane().add(txtUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 160, 290, 40));

        jLabel6.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Mật khẩu");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 210, -1, -1));

        btnLogin.setBackground(new java.awt.Color(255, 255, 255));
        btnLogin.setFont(new java.awt.Font("Segoe UI", 1, 21)); // NOI18N
        btnLogin.setForeground(new java.awt.Color(0, 153, 153));
        btnLogin.setText("Đăng nhập");
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        getContentPane().add(btnLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 290, 150, 40));
        getContentPane().add(txtPass, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 240, 240, 40));

        btnThoat.setBackground(new java.awt.Color(255, 255, 255));
        btnThoat.setFont(new java.awt.Font("Segoe UI", 1, 21)); // NOI18N
        btnThoat.setForeground(new java.awt.Color(0, 153, 153));
        btnThoat.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/dangxuatmainform.png"))); // NOI18N
        btnThoat.setText("Thoát");
        btnThoat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThoatActionPerformed(evt);
            }
        });
        getContentPane().add(btnThoat, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 380, 290, 40));

        btnREGISTER.setBackground(new java.awt.Color(255, 255, 255));
        btnREGISTER.setFont(new java.awt.Font("Segoe UI", 1, 21)); // NOI18N
        btnREGISTER.setForeground(new java.awt.Color(0, 153, 153));
        btnREGISTER.setText("Đăng ký");
        btnREGISTER.setToolTipText("");
        btnREGISTER.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnREGISTERActionPerformed(evt);
            }
        });
        getContentPane().add(btnREGISTER, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 290, 130, 40));

        lbXemPass.setForeground(new java.awt.Color(255, 255, 255));
        lbXemPass.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/hide-password.png"))); // NOI18N
        lbXemPass.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                lbXemPassAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        lbXemPass.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbXemPassMouseClicked(evt);
            }
        });
        getContentPane().add(lbXemPass, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 240, 40, 40));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Quên Mật Khẩu");
        jLabel7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel7MouseClicked(evt);
            }
        });
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 340, 140, 30));

        jLabel5.setBackground(new java.awt.Color(204, 204, 255));
        jLabel5.setForeground(new java.awt.Color(153, 204, 255));
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/Form_Login.png"))); // NOI18N
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 760, 510));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnThoatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThoatActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btnThoatActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        if (txtUsername.getText().isEmpty() || String.valueOf(txtPass.getPassword()).isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Kiểm tra số lần đăng nhập sai
        if (KTraNut >= 3) {
            JOptionPane.showMessageDialog(this, "Bạn đã nhập sai quá nhiều lần, vui lòng thử lại sau!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return; // Không thoát chương trình mà chỉ ngăn đăng nhập
        }

        // Gọi hàm đăng nhập
        login();
        KTraNut++; // Tăng số lần đăng nhập sau mỗi lần thử
    }//GEN-LAST:event_btnLoginActionPerformed

    private void lbXemPassMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbXemPassMouseClicked
         if (PT == 0) {
        txtPass.setEchoChar((char) 0); // Hiện mật khẩu
        PT = 1;
        lbXemPass.setIcon(open); // Đổi icon sang mở mắt (hoặc biểu tượng phù hợp)
    } 
    else if (PT == 1) {
        txtPass.setEchoChar('*'); // Ẩn mật khẩu
        PT = 0;
        lbXemPass.setIcon(Close); // Đổi icon về đóng mắt
    }      
    }//GEN-LAST:event_lbXemPassMouseClicked

    private void lbXemPassAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_lbXemPassAncestorAdded
        // TODO add your handling code here:
    }//GEN-LAST:event_lbXemPassAncestorAdded

    private void btnREGISTERActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnREGISTERActionPerformed
        Register rgs = new Register();
        rgs.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnREGISTERActionPerformed

    private void jLabel7MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel7MouseClicked
        QuenMK quenMK = new QuenMK(); // Không truyền OTP
        quenMK.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel7MouseClicked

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
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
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
                new LoginForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnREGISTER;
    private javax.swing.JButton btnThoat;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel lbXemPass;
    private javax.swing.JPasswordField txtPass;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
