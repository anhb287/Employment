/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;

import JdbcHelper.JdbcHelper;
import static View.LoginForm.SecurityUtil.hashPasswordMD5;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
/**
 *
 * @author PC
 */
public class QuenMatKhau extends javax.swing.JFrame {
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
    
    private String email;
    private String tenDangNhap;
    public QuenMatKhau(String email) {
         // Xóa viền cửa sổ (kể cả nút X, phóng to, thu nhỏ)
    setUndecorated(true);
    initComponents();
    this.email = email;
    setWindowRoundedCorners(30); // Đặt góc bo tròn ở đây

    setLocationRelativeTo(null);
    setTitle("Quên Mật Khẩu");

    txtPass.putClientProperty("JComponent.roundRect", true);
    txtPass.putClientProperty("JComponent.arc", 10);
    
    setResizable(false); // Chặn phóng to
    setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Chặn nút X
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
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Lỗi mã hóa MD5", e);
        }
    }
 }
 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnRegister = new javax.swing.JButton();
        txtXacNhan = new javax.swing.JPasswordField();
        btnThoat = new javax.swing.JButton();
        btnXacNhan = new javax.swing.JButton();
        lbconMK = new javax.swing.JLabel();
        lbconXemMK = new javax.swing.JLabel();
        btnDangKy = new javax.swing.JButton();
        btnDangNhap = new javax.swing.JButton();
        txtPass = new javax.swing.JPasswordField();
        lbXacnhanMK = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();

        btnRegister.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnRegister.setForeground(new java.awt.Color(102, 102, 102));
        btnRegister.setText("Đăng Kí ");
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().add(txtXacNhan, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 180, 230, 30));

        btnThoat.setFont(new java.awt.Font("Segoe UI", 3, 19)); // NOI18N
        btnThoat.setForeground(new java.awt.Color(102, 102, 102));
        btnThoat.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/dangxuatmainform.png"))); // NOI18N
        btnThoat.setText("Thoát");
        btnThoat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThoatActionPerformed(evt);
            }
        });
        getContentPane().add(btnThoat, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 300, 270, 30));

        btnXacNhan.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnXacNhan.setForeground(new java.awt.Color(102, 102, 102));
        btnXacNhan.setText("Xác Nhận");
        btnXacNhan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnXacNhanMouseClicked(evt);
            }
        });
        btnXacNhan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXacNhanActionPerformed(evt);
            }
        });
        getContentPane().add(btnXacNhan, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 220, 270, 30));

        lbconMK.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/hide-password.png"))); // NOI18N
        lbconMK.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                lbconMKAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        lbconMK.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbconMKMouseClicked(evt);
            }
        });
        getContentPane().add(lbconMK, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 120, -1, 30));

        lbconXemMK.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/hide-password.png"))); // NOI18N
        lbconXemMK.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                lbconXemMKAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        lbconXemMK.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbconXemMKMouseClicked(evt);
            }
        });
        getContentPane().add(lbconXemMK, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 180, -1, 30));

        btnDangKy.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnDangKy.setForeground(new java.awt.Color(102, 102, 102));
        btnDangKy.setText("Đăng Ký");
        btnDangKy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDangKyActionPerformed(evt);
            }
        });
        getContentPane().add(btnDangKy, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 260, 130, 30));

        btnDangNhap.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnDangNhap.setForeground(new java.awt.Color(102, 102, 102));
        btnDangNhap.setText("Đăng Nhập");
        btnDangNhap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDangNhapActionPerformed(evt);
            }
        });
        getContentPane().add(btnDangNhap, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 260, 120, 30));
        getContentPane().add(txtPass, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 120, 230, 30));

        lbXacnhanMK.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        lbXacnhanMK.setText("Xác Nhận Mật Khẩu");
        getContentPane().add(lbXacnhanMK, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 150, -1, -1));

        jLabel6.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        jLabel6.setText("Mật khẩu");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 90, -1, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI Semibold", 1, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(153, 255, 204));
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/avatar.png"))); // NOI18N
        jLabel3.setText("Quên Mật Khẩu");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 40, -1, -1));

        jLabel5.setBackground(new java.awt.Color(204, 204, 255));
        jLabel5.setForeground(new java.awt.Color(153, 204, 255));
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/NEN_MK.png"))); // NOI18N
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDangNhapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangNhapActionPerformed
        LoginForm lgf = new LoginForm();
        lgf.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnDangNhapActionPerformed

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void btnDangKyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangKyActionPerformed
        Register rgs = new Register();
        rgs.setVisible(true);
        this.dispose();      
    }//GEN-LAST:event_btnDangKyActionPerformed

    private void lbconMKAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_lbconMKAncestorAdded
        // TODO add your handling code here:
    }//GEN-LAST:event_lbconMKAncestorAdded

    private void lbconMKMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbconMKMouseClicked
        if (PT1 == 0) {
            txtPass.setEchoChar((char) 0); // Hiện mật khẩu
            PT1 = 1;
            lbconMK.setIcon(open); // Đổi icon sang mở mắt (hoặc biểu tượng phù hợp)
        }
        else if (PT1 == 1) {
            txtPass.setEchoChar('*'); // Ẩn mật khẩu
            PT1 = 0;
            lbconMK.setIcon(Close); // Đổi icon về đóng mắt
        }
    }//GEN-LAST:event_lbconMKMouseClicked

    private void lbconXemMKAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_lbconXemMKAncestorAdded
        // TODO add your handling code here:
    }//GEN-LAST:event_lbconXemMKAncestorAdded

    private void lbconXemMKMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbconXemMKMouseClicked
             if (PT2 == 0) {
            txtXacNhan.setEchoChar((char) 0); // Hiện mật khẩu
            PT2 = 1;
            lbconXemMK.setIcon(open); // Đổi icon sang mở mắt (hoặc biểu tượng phù hợp)
        }
        else if (PT2 == 1) {
            txtXacNhan.setEchoChar('*'); // Ẩn mật khẩu
            PT2 = 0;
            lbconXemMK.setIcon(Close); // Đổi icon về đóng mắt
        }
    }//GEN-LAST:event_lbconXemMKMouseClicked

    private void btnXacNhanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXacNhanActionPerformed
                  
    }//GEN-LAST:event_btnXacNhanActionPerformed

    private void btnThoatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThoatActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btnThoatActionPerformed

    private void btnXacNhanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnXacNhanMouseClicked
                String matKhau = new String(txtPass.getPassword()).trim();
             String xacNhanMatKhau = new String(txtXacNhan.getPassword()).trim();

             // Kiểm tra mật khẩu nhập lại có khớp không
             if (!matKhau.equals(xacNhanMatKhau)) {
                 JOptionPane.showMessageDialog(null, "Mật khẩu xác nhận không khớp!");
                 return;
             }

             try (Connection conn = JdbcHelper.getConnection()) {
                 // Kiểm tra xem email có tồn tại không
                 String sqlCheck = "SELECT * FROM taikhoan WHERE email = ?";
                 PreparedStatement pstCheck = conn.prepareStatement(sqlCheck);
                 pstCheck.setString(1, email); // email đã được truyền từ form trước
                 ResultSet rs = pstCheck.executeQuery();

                 if (!rs.next()) {
                     JOptionPane.showMessageDialog(null, "Email không tồn tại!");
                     return;
                 }

                 // Nếu tồn tại, mã hóa mật khẩu mới
                 String hashedPassword = hashPasswordMD5(matKhau);

                 // Cập nhật mật khẩu mới bằng email
                 String sqlUpdate = "UPDATE taikhoan SET MatKhau = ? WHERE email = ?";
                 PreparedStatement pstUpdate = conn.prepareStatement(sqlUpdate);
                 pstUpdate.setString(1, hashedPassword); // Mật khẩu đã mã hóa MD5
                 pstUpdate.setString(2, email); // Email của tài khoản

                 int updated = pstUpdate.executeUpdate();

                 if (updated > 0) {
                     JOptionPane.showMessageDialog(null, "Đổi mật khẩu thành công!");
                     // Chuyển về form đăng nhập
                     new LoginForm().setVisible(true);
                     this.dispose();
                 } else {
                     JOptionPane.showMessageDialog(null, "Lỗi khi đổi mật khẩu!");
                 }

             } catch (SQLException e) {
                 e.printStackTrace();
                 JOptionPane.showMessageDialog(null, "Lỗi kết nối cơ sở dữ liệu!");
             }
    }//GEN-LAST:event_btnXacNhanMouseClicked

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
            java.util.logging.Logger.getLogger(QuenMatKhau.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(QuenMatKhau.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(QuenMatKhau.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(QuenMatKhau.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new QuenMK().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangKy;
    private javax.swing.JButton btnDangNhap;
    private javax.swing.JButton btnRegister;
    private javax.swing.JButton btnThoat;
    private javax.swing.JButton btnXacNhan;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel lbXacnhanMK;
    private javax.swing.JLabel lbconMK;
    private javax.swing.JLabel lbconXemMK;
    private javax.swing.JPasswordField txtPass;
    private javax.swing.JPasswordField txtXacNhan;
    // End of variables declaration//GEN-END:variables
}
