
package View;
import JdbcHelper.EmailUtil;
import JdbcHelper.JdbcHelper;
import JdbcHelper.OTPGenerator;
import java.awt.Color;
import java.awt.Font;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class QuenMK extends javax.swing.JFrame {
     private String otpCode;
    private String emailTo;
    
    public QuenMK() {
        setResizable(false);
        initComponents();
        setLocationRelativeTo(null);
        addEventHandlers();

        
    }
  
      private void addEventHandlers() {
    // Xử lý sự kiện gửi mã OTP
    btnGuiMa.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            String username = txtTaikhoan.getText().trim();
            String email = txtMail.getText().trim();

            // Kiểm tra nếu các trường thông tin nhập vào là hợp lệ
            if (username.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Vui lòng nhập đầy đủ thông tin!");
                return;
            }

            // Kiểm tra tài khoản và email hợp lệ
            if (!kiemTraTaiKhoan(username, email)) {
                JOptionPane.showMessageDialog(null, "Tên đăng nhập hoặc email không chính xác!");
                return;
            }

            // Tạo mã OTP và gửi qua email
            otpCode = OTPGenerator.generateOTP();
            emailTo = email;
            EmailUtil.sendOTP(email, otpCode);
            JOptionPane.showMessageDialog(null, "Mã OTP đã được gửi đến email của bạn.");
        }
    });
}


    private boolean kiemTraTaiKhoan(String username, String email) {
        try {
            String sql = "SELECT * FROM taikhoan WHERE TenDangNhap = ? AND email = ?";
            ResultSet rs = JdbcHelper.executeQuery(sql, username, email);
          return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
           return false;
        }
    }

   private void capNhatMatKhau(String username, String matKhauMoi) {
       String sql = "UPDATE taikhoan SET MatKhau = ? WHERE TenDangNhap = ?";
       JdbcHelper.executeUpdate(sql, matKhauMoi, username);
  }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        txtMail = new javax.swing.JTextField();
        btnGuiMa = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        txtNhapOTP = new javax.swing.JTextField();
        btnXacNhanOTP = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        txtTaikhoan = new javax.swing.JTextField();
        lbtieude = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(0, 0, 255));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 3, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(204, 255, 255));
        jLabel1.setText("Nhập mail");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 160, 110, 30));

        txtMail.setBackground(new java.awt.Color(240, 248, 255));
        txtMail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMailActionPerformed(evt);
            }
        });
        getContentPane().add(txtMail, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 200, 200, 30));

        btnGuiMa.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuiMa.setText("Gửi OTP");
        btnGuiMa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnGuiMaMouseClicked(evt);
            }
        });
        getContentPane().add(btnGuiMa, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 200, 97, 30));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 3, 20)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(204, 255, 255));
        jLabel2.setText("Nhập OTP");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 240, 110, 30));

        txtNhapOTP.setBackground(new java.awt.Color(240, 248, 255));
        getContentPane().add(txtNhapOTP, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 280, 200, 31));

        btnXacNhanOTP.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnXacNhanOTP.setText("Xác Nhận");
        btnXacNhanOTP.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnXacNhanOTPMouseClicked(evt);
            }
        });
        btnXacNhanOTP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXacNhanOTPActionPerformed(evt);
            }
        });
        getContentPane().add(btnXacNhanOTP, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 280, 94, 30));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 3, 20)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(204, 255, 255));
        jLabel3.setText("Tên tài khoản");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 90, 140, 20));

        txtTaikhoan.setBackground(new java.awt.Color(240, 248, 255));
        getContentPane().add(txtTaikhoan, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 120, 290, 30));

        lbtieude.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        lbtieude.setForeground(new java.awt.Color(204, 255, 204));
        lbtieude.setText("Khôi phục mật khẩu");
        getContentPane().add(lbtieude, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 40, -1, -1));

        jLabel5.setIcon(new javax.swing.ImageIcon("C:\\Users\\ADMIN\\Downloads\\NEN_MK.png")); // NOI18N
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 680, 380));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 40, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuiMaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnGuiMaMouseClicked
     
    }//GEN-LAST:event_btnGuiMaMouseClicked

    private void btnXacNhanOTPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXacNhanOTPActionPerformed
         String nhapOTP = txtNhapOTP.getText().trim(); // Mã OTP người dùng nhập
    if (nhapOTP.equals(otpCode)) { // So sánh với mã OTP
        JOptionPane.showMessageDialog(null, "Mã OTP đúng!");
        
        // Nếu OTP đúng, mở form QuenMatKhau
        String email = txtMail.getText().trim();
        QuenMatKhau quenMatKhau = new QuenMatKhau(email); 
        quenMatKhau.setVisible(true); // Đặt true để hiển thị
        this.dispose(); // Đóng form hiện tại      
    } else {
        JOptionPane.showMessageDialog(null, "Mã OTP không chính xác!");
    }   
    }//GEN-LAST:event_btnXacNhanOTPActionPerformed

    private void txtMailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMailActionPerformed

    private void btnXacNhanOTPMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnXacNhanOTPMouseClicked
        
    }//GEN-LAST:event_btnXacNhanOTPMouseClicked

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
            java.util.logging.Logger.getLogger(QuenMK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(QuenMK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(QuenMK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(QuenMK.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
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
    private javax.swing.JButton btnGuiMa;
    private javax.swing.JButton btnXacNhanOTP;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lbtieude;
    private javax.swing.JTextField txtMail;
    private javax.swing.JTextField txtNhapOTP;
    private javax.swing.JTextField txtTaikhoan;
    // End of variables declaration//GEN-END:variables
}
