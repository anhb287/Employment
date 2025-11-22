    package View;


    import DAO.PhongBanDAO;
    import View.Quanlynhansu_form;
    import View.Tangca_Form;
    import java.awt.Color;
import java.awt.Desktop;
    import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.net.URL;
    import java.util.HashMap;
    import javax.swing.ImageIcon;
import javax.swing.JDialog;
    import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

        public class Main_Test extends javax.swing.JFrame {
        Color DefaultColor, ClickedColor;
        private String tenDangNhap;
        public static String currentUserRole;
        private int maPhongBan;
        private String tenPhongBan;
        private PhongBanDAO phongBanDAO = new PhongBanDAO();
        private int PT = 0;
        private final ImageIcon open = new ImageIcon(getClass().getResource("/Image/view.png")), Close = new ImageIcon(getClass().getResource("/Image/hide-password.png"));
        private final HashMap<String, Integer> phongBanMap = new HashMap<>();

        public Main_Test() {
            setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            initComponents();
            setAppIcon();
            setTitle("Quản Lý Nhân Sự");
            DefaultColor = new Color(204, 255, 255);
            ClickedColor = new Color(255, 204, 204);
            setExtendedState(JFrame.MAXIMIZED_BOTH); // Mở rộng cửa sổ toàn màn hình
            setLocationRelativeTo(null);
            setResizable(false); 

        }
         private void setAppIcon() {
        try {
            URL iconURL = getClass().getResource("/Image/Subject.png");
            if (iconURL != null) {
                ImageIcon icon = new ImageIcon(iconURL);
                setIconImage(icon.getImage());
            } else {
                System.out.println("Không tìm thấy file icon!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
        
        public void setTenDangNhap(String tenDangNhap, String role) {
        lblUserTag.setText("Xin chào, " + tenDangNhap);
        setPermissions(role);
        }
            private void setPermissions(String role) {
            // Ẩn tất cả các nút trước
            lbNhanVien.setVisible(false);
            lbDaotao.setVisible(false);
            lbPhongban.setVisible(false);
            lbHopdong.setVisible(false);
            lbChamcong.setVisible(false);   
            lbTangca.setVisible(false);
            lbLichlamviec.setVisible(false);


            // Hiển thị những nút phù hợp với vai trò
            if (role.equalsIgnoreCase("admin")) {
                lbNhanVien.setVisible(true);
                lbTangca.setVisible(true);
                lbLichlamviec.setVisible(true);
                lbChamcong.setVisible(true);
                lbDaotao.setVisible(true);
                lbPhongban.setVisible(true);
                lbHopdong.setVisible(true);
                
            } else if (role.equalsIgnoreCase("quanly")) {
                lbNhanVien.setVisible(true);
                lbTangca.setVisible(true);
                lbLichlamviec.setVisible(true);
                lbChamcong.setVisible(true);
                lbDaotao.setVisible(true);
                lbHopdong.setVisible(true);

            } else if (role.equalsIgnoreCase("nhanvien")) {
                lbNhanVien.setVisible(true);
                lbTangca.setVisible(true);
                lbLichlamviec.setVisible(true);
                lbChamcong.setVisible(true);

            }
        }


        private void resetAllMenuLabels() {
        JLabel[] labels = { lbNhanVien, lbTangca, lbLichlamviec, lbChamcong, lbDaotao, lbHopdong, lbPhongban };
        for (JLabel label : labels) {
        label.setOpaque(true);
        label.setBackground(new Color(204, 255, 255)); // Màu nền mặc định (ví dụ xanh nhạt)
        label.setForeground(Color.BLACK); // Màu chữ mặc định
        label.setFont(label.getFont().deriveFont(Font.PLAIN)); // Không in đậm
    }
}
        // Phần đăng xuất
    public void logout() {
    int confirm = JOptionPane.showConfirmDialog(this, 
        "Bạn có chắc chắn muốn đăng xuất không?", 
        "Xác nhận đăng xuất", 
        JOptionPane.YES_NO_OPTION, 
        JOptionPane.QUESTION_MESSAGE);

   if (confirm == JOptionPane.YES_OPTION) {
    // Tạo hộp thoại thông báo đăng xuất (Modal để khóa chương trình)
    JDialog dialog = new JDialog(this, "Đang đăng xuất", true);
    JLabel label = new JLabel("<html><center><b>Đang đăng xuất...</b><br>Vui lòng chờ!</center></html>", JLabel.CENTER);

    dialog.setSize(250, 120);
    dialog.setLocationRelativeTo(this);
    dialog.setUndecorated(true); // Không viền
    dialog.add(label);

    // Tạo một SwingWorker để xử lý nền
    SwingWorker<Void, Void> worker = new SwingWorker<>() {
        @Override
        protected Void doInBackground() throws Exception {
            Thread.sleep(10); // Chờ 4 giây
            return null;
        }

        @Override
        protected void done() {
            dialog.dispose(); // Đóng hộp thoại
            dispose(); // Đóng form chính
            new LoginForm().setVisible(true); // Mở form đăng nhập
        }
    };

    // Hiển thị hộp thoại loading trước khi chạy worker
    worker.execute();
    dialog.setVisible(true); // Giữ hộp thoại mở cho đến khi worker hoàn tất
}

}
    // Hàm chuyển panel
      int width = 263;
      int height = 795;
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnChinh = new javax.swing.JPanel();
        pnMenu = new javax.swing.JPanel();
        UserIcon = new javax.swing.JLabel();
        lblUserTag = new javax.swing.JLabel();
        lbNhanVien = new javax.swing.JLabel();
        lbTangca = new javax.swing.JLabel();
        lbLichlamviec = new javax.swing.JLabel();
        lbChamcong = new javax.swing.JLabel();
        lbDaotao = new javax.swing.JLabel();
        lbHopdong = new javax.swing.JLabel();
        lbPhongban = new javax.swing.JLabel();
        lbDangxuat = new javax.swing.JLabel();
        pnDesktop = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnChinh.setPreferredSize(new java.awt.Dimension(1978, 629));
        pnChinh.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnMenu.setBackground(new java.awt.Color(204, 255, 255));
        pnMenu.setPreferredSize(new java.awt.Dimension(263, 795));
        pnMenu.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        UserIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/logo_PM.png"))); // NOI18N
        pnMenu.add(UserIcon, new org.netbeans.lib.awtextra.AbsoluteConstraints(2, 13, 230, 130));

        lblUserTag.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblUserTag.setText("@USER");
        pnMenu.add(lblUserTag, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 161, 261, -1));

        lbNhanVien.setFont(new java.awt.Font("Segoe UI", 0, 17)); // NOI18N
        lbNhanVien.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/nhansu_Form1.png"))); // NOI18N
        lbNhanVien.setText("Nhân Viên");
        lbNhanVien.setPreferredSize(new java.awt.Dimension(144, 55));
        lbNhanVien.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                lbNhanVienAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        lbNhanVien.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbNhanVienMouseClicked(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                lbNhanVienMousePressed(evt);
            }
        });
        pnMenu.add(lbNhanVien, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 204, 260, 47));

        lbTangca.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lbTangca.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/Tangca.png"))); // NOI18N
        lbTangca.setText("Tăng Ca");
        lbTangca.setPreferredSize(new java.awt.Dimension(144, 55));
        lbTangca.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbTangcaMouseClicked(evt);
            }
        });
        pnMenu.add(lbTangca, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 269, 260, 47));

        lbLichlamviec.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lbLichlamviec.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/Lichlamviec1.png"))); // NOI18N
        lbLichlamviec.setText("Lịch Làm Việc");
        lbLichlamviec.setPreferredSize(new java.awt.Dimension(144, 55));
        lbLichlamviec.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbLichlamviecMouseClicked(evt);
            }
        });
        pnMenu.add(lbLichlamviec, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 340, 260, 47));

        lbChamcong.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lbChamcong.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/chamcong1.png"))); // NOI18N
        lbChamcong.setText("Chấm Công");
        lbChamcong.setPreferredSize(new java.awt.Dimension(144, 55));
        lbChamcong.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbChamcongMouseClicked(evt);
            }
        });
        pnMenu.add(lbChamcong, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 410, 260, 45));

        lbDaotao.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lbDaotao.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/FormDaoTao1.png"))); // NOI18N
        lbDaotao.setText("Đào Tạo");
        lbDaotao.setPreferredSize(new java.awt.Dimension(144, 55));
        lbDaotao.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbDaotaoMouseClicked(evt);
            }
        });
        pnMenu.add(lbDaotao, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 480, 260, -1));

        lbHopdong.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lbHopdong.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/HopDong1.png"))); // NOI18N
        lbHopdong.setText("Hợp Đồng");
        lbHopdong.setPreferredSize(new java.awt.Dimension(144, 55));
        lbHopdong.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbHopdongMouseClicked(evt);
            }
        });
        pnMenu.add(lbHopdong, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 550, 260, -1));

        lbPhongban.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lbPhongban.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/Phongban111.png"))); // NOI18N
        lbPhongban.setText("Phòng Ban");
        lbPhongban.setPreferredSize(new java.awt.Dimension(144, 55));
        lbPhongban.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbPhongbanMouseClicked(evt);
            }
        });
        pnMenu.add(lbPhongban, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 630, 260, -1));

        lbDangxuat.setFont(new java.awt.Font("Segoe UI", 3, 17)); // NOI18N
        lbDangxuat.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/dangxuatmainform.png"))); // NOI18N
        lbDangxuat.setText("Đăng Xuất");
        lbDangxuat.setPreferredSize(new java.awt.Dimension(144, 55));
        lbDangxuat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbDangxuatMouseClicked(evt);
            }
        });
        pnMenu.add(lbDangxuat, new org.netbeans.lib.awtextra.AbsoluteConstraints(53, 790, 140, 38));

        pnChinh.add(pnMenu, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 840));

        pnDesktop.setBackground(new java.awt.Color(255, 255, 255));
        pnDesktop.setPreferredSize(new java.awt.Dimension(1978, 629));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 28)); // NOI18N
        jLabel1.setText("      Hướng Dẫn Sử Dụng Phần Mềm");
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });

        jLabel2.setBackground(new java.awt.Color(204, 204, 255));
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/nenmain.png"))); // NOI18N

        javax.swing.GroupLayout pnDesktopLayout = new javax.swing.GroupLayout(pnDesktop);
        pnDesktop.setLayout(pnDesktopLayout);
        pnDesktopLayout.setHorizontalGroup(
            pnDesktopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnDesktopLayout.createSequentialGroup()
                .addGroup(pnDesktopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnDesktopLayout.createSequentialGroup()
                        .addGap(400, 400, 400)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 590, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 1340, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(380, 380, 380))
        );
        pnDesktopLayout.setVerticalGroup(
            pnDesktopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnDesktopLayout.createSequentialGroup()
                .addGap(300, 300, 300)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 930, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pnChinh.add(pnDesktop, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 0, 1720, 840));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnChinh, javax.swing.GroupLayout.PREFERRED_SIZE, 2085, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnChinh, javax.swing.GroupLayout.PREFERRED_SIZE, 839, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void lbNhanVienMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbNhanVienMouseClicked
   // Khởi tạo form Quản lý nhân viên
        Quanlynhansu_form ns = new Quanlynhansu_form();
    // Xóa tất cả nội dung cũ của pnDesktop trước khi thêm form mới
    pnDesktop.removeAll();
    pnDesktop.add(ns).setVisible(true);
    // Cập nhật lại giao diện
    pnDesktop.revalidate();
    pnDesktop.repaint();
    resetAllMenuLabels();
    // Thiết lập giao diện cho label lbNhanVien
    lbNhanVien.setOpaque(true); // Bật chế độ hiển thị nền
    lbNhanVien.setBackground(new Color(0, 150, 136)); //Xanh ngọc tiêu chuẩn (Material Design)
    lbNhanVien.setForeground(Color.WHITE); // Đổi màu chữ thành trắng để dễ nhìn
    lbNhanVien.setFont(lbNhanVien.getFont().deriveFont(Font.BOLD)); // Chữ in đậm
    }//GEN-LAST:event_lbNhanVienMouseClicked

    private void lbNhanVienAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_lbNhanVienAncestorAdded
        
    }//GEN-LAST:event_lbNhanVienAncestorAdded

    private void lbNhanVienMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbNhanVienMousePressed
   
    }//GEN-LAST:event_lbNhanVienMousePressed

    private void lbTangcaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbTangcaMouseClicked
    // Khởi tạo form Quản lý Tang ca
        Tangca_Form tc = new Tangca_Form();
    // Xóa tất cả nội dung cũ của pnDesktop trước khi thêm form mới
    pnDesktop.removeAll();
    pnDesktop.add(tc).setVisible(true);
    // Cập nhật lại giao diện
    pnDesktop.revalidate();
    pnDesktop.repaint();
    resetAllMenuLabels();
    // Thiết lập giao diện cho label Lbtangca
    lbTangca.setOpaque(true); // Bật chế độ hiển thị nền
    lbTangca.setBackground(new Color(0, 150, 136)); //Xanh ngọc tiêu chuẩn (Material Design)
    lbTangca.setForeground(Color.WHITE); // Đổi màu chữ thành trắng để dễ nhìn
    lbTangca.setFont(lbTangca.getFont().deriveFont(Font.BOLD)); // Chữ in đậm
    }//GEN-LAST:event_lbTangcaMouseClicked

    private void lbLichlamviecMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbLichlamviecMouseClicked
    // Khởi tạo form Quản lý lịch làm việc 
    String role = currentUserRole; // bạn lưu role khi đăng nhập
    Lichlamviec_Form lichForm = new Lichlamviec_Form(role);
    lichForm.setVisible(true);
    // Xóa tất cả nội dung cũ của pnDesktop trước khi thêm form mới
    pnDesktop.removeAll();
    pnDesktop.add(lichForm).setVisible(true);
    // Cập nhật lại giao diện
    pnDesktop.revalidate();
    pnDesktop.repaint();
    resetAllMenuLabels();

    // Thiết lập giao diện cho label Lbtangca
    lbLichlamviec.setOpaque(true); // Bật chế độ hiển thị nền
    lbLichlamviec.setBackground(new Color(0, 150, 136)); //Xanh ngọc tiêu chuẩn (Material Design)
    lbLichlamviec.setForeground(Color.WHITE); // Đổi màu chữ thành trắng để dễ nhìn
    lbLichlamviec.setFont(lbTangca.getFont().deriveFont(Font.BOLD)); // Chữ in đậm
    }//GEN-LAST:event_lbLichlamviecMouseClicked

    private void lbChamcongMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbChamcongMouseClicked
    // Khởi tạo form Quản lý chấm công
        Chamcong_Form cc = new Chamcong_Form();
    // Xóa tất cả nội dung cũ của pnDesktop trước khi thêm form mới
    pnDesktop.removeAll();
    pnDesktop.add(cc).setVisible(true);
    // Cập nhật lại giao diện
    pnDesktop.revalidate();
    pnDesktop.repaint();
    resetAllMenuLabels();

    // Thiết lập giao diện cho label Lbtangca
    lbChamcong.setOpaque(true); // Bật chế độ hiển thị nền
    lbChamcong.setBackground(new Color(0, 150, 136)); //Xanh ngọc tiêu chuẩn (Material Design)
    lbChamcong.setForeground(Color.WHITE); // Đổi màu chữ thành trắng để dễ nhìn
    lbChamcong.setFont(lbChamcong.getFont().deriveFont(Font.BOLD)); // Chữ in đậm
    }//GEN-LAST:event_lbChamcongMouseClicked

    private void lbDaotaoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbDaotaoMouseClicked
    // Khởi tạo form Quản lý đào tạo
    Daotao_Form daotao_Form = new Daotao_Form();
    // Xóa tất cả nội dung cũ của pnDesktop trước khi thêm form mới
    pnDesktop.removeAll();
    pnDesktop.add(daotao_Form).setVisible(true);
    // Cập nhật lại giao diện
    pnDesktop.revalidate();
    pnDesktop.repaint();    
    resetAllMenuLabels();
    // Thiết lập giao diện cho label Lbtangca
    lbDaotao.setOpaque(true); // Bật chế độ hiển thị nền
    lbDaotao.setBackground(new Color(0, 150, 136)); //Xanh ngọc tiêu chuẩn (Material Design)
    lbDaotao.setForeground(Color.WHITE); // Đổi màu chữ thành trắng để dễ nhìn
    lbDaotao.setFont(lbTangca.getFont().deriveFont(Font.BOLD)); // Chữ in đậm
    }//GEN-LAST:event_lbDaotaoMouseClicked

    private void lbHopdongMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbHopdongMouseClicked
    // Khởi tạo form Quản lý hợp đồng
    Hopdong_Form hd = new Hopdong_Form();
    // Xóa tất cả nội dung cũ của pnDesktop trước khi thêm form mới
    pnDesktop.removeAll();
    pnDesktop.add(hd).setVisible(true);
    // Cập nhật lại giao diện
    pnDesktop.revalidate();
    pnDesktop.repaint();
    resetAllMenuLabels();

    // Thiết lập giao diện cho label Lbtangca
    lbHopdong.setOpaque(true); // Bật chế độ hiển thị nền
    lbHopdong.setBackground(new Color(0, 150, 136)); //Xanh ngọc tiêu chuẩn (Material Design)
    lbHopdong.setForeground(Color.WHITE); // Đổi màu chữ thành trắng để dễ nhìn
    lbHopdong.setFont(lbHopdong.getFont().deriveFont(Font.BOLD)); // Chữ in đậm
    }//GEN-LAST:event_lbHopdongMouseClicked

    private void lbPhongbanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbPhongbanMouseClicked
    // Khởi tạo form Quản lý phòng ban 
    Phongban_form pbf = new Phongban_form();
    // Xóa tất cả nội dung cũ của pnDesktop trước khi thêm form mới
    pnDesktop.removeAll();
    pnDesktop.add(pbf).setVisible(true);
    // Cập nhật lại giao diện
    pnDesktop.revalidate();
    pnDesktop.repaint();
        resetAllMenuLabels();

    // Thiết lập giao diện cho label Lbtangca
    lbPhongban.setOpaque(true); // Bật chế độ hiển thị nền
    lbPhongban.setBackground(new Color(0, 150, 136)); //Xanh ngọc tiêu chuẩn (Material Design)
    lbPhongban.setForeground(Color.WHITE); // Đổi màu chữ thành trắng để dễ nhìn
    lbPhongban.setFont(lbPhongban.getFont().deriveFont(Font.BOLD)); // Chữ in đậm
    }//GEN-LAST:event_lbPhongbanMouseClicked

    private void lbDangxuatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbDangxuatMouseClicked
        logout();
    }//GEN-LAST:event_lbDangxuatMouseClicked

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        try {
            File file = new File("Hướng dẫn sử dụng.docx");

            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy file hướng dẫn!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int result = JOptionPane.showConfirmDialog(this,
                "Bạn có muốn mở file hướng dẫn sử dụng?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

            if (result == JOptionPane.YES_OPTION) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                } else {
                    JOptionPane.showMessageDialog(this, "Không hỗ trợ mở file trên hệ thống này.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi mở file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jLabel1MouseClicked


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
            java.util.logging.Logger.getLogger(Main_Test.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Main_Test.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Main_Test.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Main_Test.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Main_Test().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel UserIcon;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel lbChamcong;
    private javax.swing.JLabel lbDangxuat;
    private javax.swing.JLabel lbDaotao;
    private javax.swing.JLabel lbHopdong;
    private javax.swing.JLabel lbLichlamviec;
    private javax.swing.JLabel lbNhanVien;
    private javax.swing.JLabel lbPhongban;
    private javax.swing.JLabel lbTangca;
    private javax.swing.JLabel lblUserTag;
    private javax.swing.JPanel pnChinh;
    private javax.swing.JPanel pnDesktop;
    private javax.swing.JPanel pnMenu;
    // End of variables declaration//GEN-END:variables
}
